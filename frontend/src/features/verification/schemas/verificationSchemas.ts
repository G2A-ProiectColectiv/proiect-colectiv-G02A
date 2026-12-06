import { z } from "zod";

// Dimensiunea maxima permisa pentru un document.
export const MAX_DOCUMENT_SIZE = 10 * 1024 * 1024;

// Tipurile MIME acceptate pentru documente.
export const ACCEPTED_DOCUMENT_TYPES = [
  "image/jpeg",
  "image/png",
  "application/pdf",
];

// Valideaza existenta, dimensiunea si tipul documentului.
export const documentSchema = z
  .custom<File>(
    (file) =>
      typeof File !== "undefined" && file instanceof File,
    { message: "Selectează un document." }
  )
  .refine(
    (file) => file instanceof File && file.size > 0,
    "Documentul este gol."
  )
  .refine(
    (file) =>
      file instanceof File && file.size <= MAX_DOCUMENT_SIZE,
    "Documentul nu poate depăși 10 MB."
  )
  .refine(
    (file) =>
      file instanceof File &&
      ACCEPTED_DOCUMENT_TYPES.includes(file.type),
    "Sunt acceptate doar documente JPG, PNG sau PDF."
  );

// Valideaza formularul de verificare a identitatii.
export const identityVerificationSchema = z.object({
  idFront: documentSchema,
  idBack: documentSchema,
  consent: z.boolean().refine(
    (value) => value === true,
    "Trebuie să îți exprimi consimțământul."
  ),
});

// Valideaza formularul de verificare a proprietatii.
export const propertyVerificationSchema = z.object({
  listingId: z.number().int().positive(),
  landRegistry: documentSchema,
});

// Tipurile datelor din formulare.
export type IdentityVerificationFormValues = z.infer<
  typeof identityVerificationSchema
>;

export type PropertyVerificationFormValues = z.infer<
  typeof propertyVerificationSchema
>;
