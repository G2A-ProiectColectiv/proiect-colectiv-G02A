package ro.rentalplatform.alert;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import ro.rentalplatform.alert.domain.AlertReason;
import ro.rentalplatform.alert.job.DailyDigestJob;
import ro.rentalplatform.alert.job.InstantAlertJob;
import ro.rentalplatform.alert.job.WeeklyDigestJob;
import ro.rentalplatform.alert.service.AlertDispatchService;
import ro.rentalplatform.alert.service.AlertService;
import ro.rentalplatform.alert.unsubscribe.UnsubscribeTokenService;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.service.AlertableSearch;
import ro.rentalplatform.savedsearch.service.SavedSearchAlertSource;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verificările din „Cum verifici că etapa e gata” (2.10), cu baza de date reală și emailul interceptat. */
class AlertFlowIntegrationTest extends AlertTestSupport {

    private static final String CLUJ_EUR = "{ \"city\": \"Cluj-Napoca\", \"currency\": \"EUR\" }";

    @Autowired
    private AlertService alertService;
    @Autowired
    private AlertDispatchService dispatchService;
    @Autowired
    private InstantAlertJob instantJob;
    @Autowired
    private DailyDigestJob dailyJob;
    @Autowired
    private WeeklyDigestJob weeklyJob;
    @Autowired
    private SavedSearchAlertSource alertSource;
    @Autowired
    private UnsubscribeTokenService tokenService;

    private void awaitDelivery(long searchId, int count) {
        await().atMost(Duration.ofSeconds(10)).until(() -> deliveries(searchId) == count);
    }

    private void settle() throws InterruptedException {
        Thread.sleep(400); // lasă să se termine procesările async ale anunțurilor create în test
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> sentModel() {
        ArgumentCaptor<Map<String, Object>> model = ArgumentCaptor.forClass(Map.class);
        verify(emailService).send(anyString(), anyString(), eq("email/saved-search-alert"), model.capture());
        return model.getValue();
    }

    // ------------------------------------------------------------ înregistrarea potrivirilor

    @Test
    void publishingAMatchingListingRecordsAPendingDeliveryAndOnlyForMatchingSearches() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long cluj = createSearch(tenant, "Cluj euro", CLUJ_EUR, "INSTANT");
        long bucharest = createSearch(tenant, "București", "{ \"city\": \"București\" }", "INSTANT");
        long off = createSearch(tenant, "Oprită", CLUJ_EUR, "OFF");

        createListing(landlord, "Cluj-Napoca", "RON", 2000);
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);

        awaitDelivery(cluj, 1);
        settle();
        assertEquals(1, deliveries(cluj));
        assertEquals(1, pendingDeliveries(cluj));
        assertEquals(0, deliveries(bucharest));
        assertEquals(0, deliveries(off));
        assertEquals("NEW", jdbc.queryForObject(
                "select reason from alert_deliveries where listing_id = ?", String.class, listing));
        verifyNoInteractions(emailService); // fereastra de grupare nu s-a scurs încă
    }

    @Test
    void reactivatedListingTriggersAlertButTheSameListingNeverTwiceForTheSameSearch() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        settle();
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "INSTANT");

        changeStatus(landlord, listing, "RENTED");
        settle();
        assertEquals(0, deliveries(search), "închirierea nu declanșează alerte");

        changeStatus(landlord, listing, "ACTIVE");
        awaitDelivery(search, 1);
        assertEquals("REACTIVATED", jdbc.queryForObject(
                "select reason from alert_deliveries where saved_search_id = ?", String.class, search));

        // aceeași căutare, același anunț, a doua reactivare: nu intră a doua oară (ALERT-05)
        changeStatus(landlord, listing, "UNAVAILABLE");
        changeStatus(landlord, listing, "ACTIVE");
        settle();
        assertEquals(1, deliveries(search));
    }

    private void changeStatus(String landlordToken, long listingId, String status) throws Exception {
        mockMvc.perform(patch("/api/listings/" + listingId + "/status")
                .header("Authorization", "Bearer " + landlordToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"status\": \"" + status + "\" }"))
            .andExpect(status().isOk());
    }

    @Test
    void recordingTheSameMatchTwiceIsIdempotent() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Oriunde", "{}", "OFF");
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);

        assertTrue(alertService.record(search, listing, AlertReason.NEW));
        assertFalse(alertService.record(search, listing, AlertReason.REACTIVATED));

        assertEquals(1, deliveries(search));
    }

    // ------------------------------------------------------------ „imediat”, cu grupare

    @Test
    void instantAlertsInsideTheWindowGoOutAsASingleEmail() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "INSTANT");
        settle();
        long first = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        long second = createListing(landlord, "Cluj-Napoca", "EUR", 410);
        long third = createListing(landlord, "Cluj-Napoca", "EUR", 420);
        awaitDelivery(search, 3);
        // rândurile primesc momentele ceasului de test: t0, t0+5, t0+10 minute
        jdbc.update("update alert_deliveries set created_at = ? where listing_id = ?",
                java.sql.Timestamp.from(START), first);
        jdbc.update("update alert_deliveries set created_at = ? where listing_id = ?",
                java.sql.Timestamp.from(START.plus(Duration.ofMinutes(5))), second);
        jdbc.update("update alert_deliveries set created_at = ? where listing_id = ?",
                java.sql.Timestamp.from(START.plus(Duration.ofMinutes(10))), third);

        clock.set(START.plus(Duration.ofMinutes(14)));
        instantJob.run();
        verifyNoInteractions(emailService);

        clock.set(START.plus(Duration.ofMinutes(15)));
        instantJob.run();

        Map<String, Object> model = sentModel();
        assertEquals("Cluj euro", model.get("searchName"));
        assertEquals(3, ((List<?>) model.get("listings")).size());
        assertEquals(0, model.get("extraCount"));
        assertEquals(0, pendingDeliveries(search));
        assertNotNull(jdbc.queryForObject("select last_sent_at from saved_searches where id = ?",
                java.sql.Timestamp.class, search));

        instantJob.run(); // nimic în așteptare: niciun al doilea email
        verify(emailService, times(1)).send(anyString(), anyString(), anyString(), any());
    }

    @Test
    void emailContainsOnlyPublicListingDataAndBothLinks() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "INSTANT");
        settle();
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        awaitDelivery(search, 1);

        clock.set(START.plus(Duration.ofHours(1)));
        instantJob.run();

        Map<String, Object> model = sentModel();
        assertTrue(model.get("manageUrl").toString().endsWith("/saved-searches"));
        assertTrue(model.get("unsubscribeUrl").toString().contains("/unsubscribe?token="));
        Map<?, ?> shown = (Map<?, ?>) ((List<?>) model.get("listings")).get(0);
        assertTrue(shown.get("url").toString().endsWith("/listings/" + listing));
        assertEquals("400 EUR", shown.get("price"));
        assertFalse(model.toString().contains("owner@test.ro"), "fără date personale ale altor utilizatori");
        assertFalse(model.toString().contains("0712"));
    }

    // ------------------------------------------------------------ rezumate

    @Test
    void dailyDigestSendsOnlyDailySearchesWithNewMatchesAndWeeklyIsSeparate() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long daily = createSearch(tenant, "Zilnic", CLUJ_EUR, "DAILY");
        long dailyEmpty = createSearch(tenant, "Zilnic fără noutăți", "{ \"city\": \"Iași\" }", "DAILY");
        long weekly = createSearch(tenant, "Săptămânal", CLUJ_EUR, "WEEKLY");
        settle();
        createListing(landlord, "Cluj-Napoca", "EUR", 400);
        awaitDelivery(daily, 1);
        awaitDelivery(weekly, 1);

        weeklyJob.run();
        verify(emailService, times(1)).send(anyString(), contains("Săptămânal"), anyString(), any());
        verify(emailService, never()).send(anyString(), contains("Zilnic"), anyString(), any());

        dailyJob.run();
        verify(emailService, times(1)).send(anyString(), contains("„Zilnic”"), anyString(), any());
        verify(emailService, never()).send(anyString(), contains("fără noutăți"), anyString(), any());
        assertEquals(0, deliveries(dailyEmpty));

        dailyJob.run(); // rândurile au fost trimise: nu mai pleacă nimic
        weeklyJob.run();
        verify(emailService, times(2)).send(anyString(), anyString(), anyString(), any());
        assertEquals(0, pendingDeliveries(daily) + pendingDeliveries(weekly));
    }

    @Test
    void moreThanTenListingsAreShownAsTenPlusTheRemainder() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Oriunde", "{}", "DAILY");
        settle();
        for (int i = 0; i < 12; i++) {
            createListing(landlord, "Cluj-Napoca", "EUR", 300 + i);
        }
        awaitDelivery(search, 12);

        dailyJob.run();

        Map<String, Object> model = sentModel();
        assertEquals(10, ((List<?>) model.get("listings")).size());
        assertEquals(2, model.get("extraCount"));
        assertEquals(0, pendingDeliveries(search), "și cele două din „și încă 2” se consideră trimise");
    }

    @Test
    void searchWithAlertsOffGetsNoEmail() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Oprită", "{}", "OFF");
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        alertService.record(search, listing, AlertReason.NEW);
        AlertableSearch off = alertSource.findById(search).orElseThrow();

        assertFalse(dispatchService.dispatch(off, List.of()));
        dailyJob.run();
        weeklyJob.run();
        clock.set(START.plus(Duration.ofDays(1)));
        instantJob.run();

        verifyNoInteractions(emailService);
    }

    @Test
    void deliveriesForListingsThatStoppedBeingActiveAreDroppedNotSent() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "DAILY");
        settle();
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        awaitDelivery(search, 1);
        changeStatus(landlord, listing, "RENTED");

        dailyJob.run();

        verifyNoInteractions(emailService);
        assertEquals(0, deliveries(search));
    }

    @Test
    void staleDeliveriesAreDiscardedInsteadOfBeingSentLate() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Oriunde", "{}", "DAILY");
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        alertService.record(search, listing, AlertReason.NEW);

        clock.set(START.plus(Duration.ofDays(30)));
        dailyJob.run();

        verifyNoInteractions(emailService);
        assertEquals(0, deliveries(search));
    }

    // ------------------------------------------------------------ eșecuri

    @Test
    void failedEmailKeepsTheDeliveryPendingAndTheListingPublished() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "INSTANT");
        settle();
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        awaitDelivery(search, 1);
        doThrow(new IllegalStateException("SMTP căzut")).when(emailService)
                .send(anyString(), anyString(), anyString(), any());

        clock.set(START.plus(Duration.ofHours(1)));
        instantJob.run(); // nu aruncă

        assertEquals(1, pendingDeliveries(search));
        assertEquals("ACTIVE", jdbc.queryForObject("select status from listings where id = ?", String.class, listing));

        org.mockito.Mockito.reset(emailService);
        instantJob.run();
        verify(emailService, times(1)).send(anyString(), anyString(), anyString(), any());
        assertEquals(0, pendingDeliveries(search));
    }

    // ------------------------------------------------------------ dezabonare

    @Test
    void unsubscribeSetsFrequencyToOffWithoutAuthenticationAndKeepsTheSearch() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "DAILY");
        long userId = jdbc.queryForObject("select user_id from saved_searches where id = ?", Long.class, search);
        String token = tokenService.create(search, userId);

        mockMvc.perform(get("/api/alerts/unsubscribe").param("token", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.searchName").value("Cluj euro"));
        assertEquals("DAILY", frequency(search), "GET doar arată, nu schimbă nimic");

        mockMvc.perform(post("/api/alerts/unsubscribe").param("token", token)).andExpect(status().isNoContent());
        assertEquals("OFF", frequency(search));
        mockMvc.perform(post("/api/alerts/unsubscribe").param("token", token)).andExpect(status().isNoContent());
        assertEquals("OFF", frequency(search));
        assertEquals(1, jdbc.queryForObject("select count(*) from saved_searches", Integer.class));
    }

    @Test
    void invalidOrModifiedTokenGives400AndDeletedSearchGives404() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "DAILY");
        long userId = jdbc.queryForObject("select user_id from saved_searches where id = ?", Long.class, search);
        String token = tokenService.create(search, userId);

        mockMvc.perform(post("/api/alerts/unsubscribe").param("token", token + "x"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/alerts/unsubscribe").param("token", "gunoi"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/alerts/unsubscribe")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/alerts/unsubscribe").param("token", "gunoi")).andExpect(status().isBadRequest());
        assertEquals("DAILY", frequency(search));

        jdbc.update("delete from saved_searches where id = ?", search);
        mockMvc.perform(post("/api/alerts/unsubscribe").param("token", token)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/alerts/unsubscribe").param("token", token)).andExpect(status().isNotFound());
    }

    @Test
    void tokenOfAnotherUserDoesNotUnsubscribeTheSearch() throws Exception {
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "DAILY");
        String forged = tokenService.create(search, 999_999L);

        mockMvc.perform(post("/api/alerts/unsubscribe").param("token", forged)).andExpect(status().isNotFound());

        assertEquals("DAILY", frequency(search));
    }

    @Test
    void unsubscribedSearchStopsReceivingAlerts() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        long search = createSearch(tenant, "Cluj euro", CLUJ_EUR, "INSTANT");
        long userId = jdbc.queryForObject("select user_id from saved_searches where id = ?", Long.class, search);
        mockMvc.perform(post("/api/alerts/unsubscribe").param("token", tokenService.create(search, userId)))
            .andExpect(status().isNoContent());
        settle();

        createListing(landlord, "Cluj-Napoca", "EUR", 400);
        settle();

        assertEquals(0, deliveries(search));
        verifyNoInteractions(emailService);
        assertEquals(AlertFrequency.OFF, alertSource.findById(search).orElseThrow().frequency());
    }

    private String frequency(long searchId) {
        return jdbc.queryForObject("select frequency from saved_searches where id = ?", String.class, searchId);
    }
}
