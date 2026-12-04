CREATE TABLE conversations (
    id              BIGSERIAL PRIMARY KEY,
    tenant_id       BIGINT NOT NULL,
    landlord_id     BIGINT NOT NULL,
    listing_id      BIGINT,
    request_id      BIGINT,
    last_message_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_conversations_tenant   FOREIGN KEY (tenant_id)   REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_conversations_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_conversations_listing  FOREIGN KEY (listing_id)  REFERENCES listings(id) ON DELETE RESTRICT,
    CONSTRAINT fk_conversations_request  FOREIGN KEY (request_id)  REFERENCES rental_requests(id) ON DELETE RESTRICT,

    -- Exact un element: anunț sau cerere (CHAT-01, CHAT-02)
    CONSTRAINT chk_conversation_one_target
        CHECK ((listing_id IS NULL) <> (request_id IS NULL)),
    CONSTRAINT chk_conversation_distinct_users
        CHECK (tenant_id <> landlord_id)
);

-- O singură conversație pe pereche și element, chiar la cereri simultane (CHAT-03)
CREATE UNIQUE INDEX uk_conversations_listing_pair
    ON conversations (listing_id, tenant_id, landlord_id) WHERE listing_id IS NOT NULL;
CREATE UNIQUE INDEX uk_conversations_request_pair
    ON conversations (request_id, tenant_id, landlord_id) WHERE request_id IS NOT NULL;

CREATE INDEX idx_conversations_tenant   ON conversations (tenant_id, last_message_at DESC);
CREATE INDEX idx_conversations_landlord ON conversations (landlord_id, last_message_at DESC);

CREATE TABLE messages (
    id              BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_id       BIGINT NOT NULL,
    body            VARCHAR(2000) NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at         TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_messages_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_sender       FOREIGN KEY (sender_id)       REFERENCES users(id) ON DELETE RESTRICT
);

CREATE INDEX idx_messages_conversation_created ON messages (conversation_id, created_at DESC);
CREATE INDEX idx_messages_conversation_read    ON messages (conversation_id, read_at);

CREATE TABLE conversation_user_state (
    conversation_id BIGINT NOT NULL,
    user_id         BIGINT NOT NULL,
    hidden          BOOLEAN NOT NULL DEFAULT FALSE,
    blocked         BOOLEAN NOT NULL DEFAULT FALSE,

    PRIMARY KEY (conversation_id, user_id),
    CONSTRAINT fk_conv_state_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_conv_state_user         FOREIGN KEY (user_id)         REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_conv_state_user ON conversation_user_state (user_id);
