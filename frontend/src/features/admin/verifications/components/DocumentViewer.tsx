"use client";

import { useEffect, useState } from "react";
import Image from "next/image";

import { Button } from "@/shared/components/Button";
import { Spinner } from "@/shared/components/Spinner";
import {
  getApiErrorMessage,
  getApiErrorStatus,
} from "@/shared/api/apiError";

import type { DocumentKind } from "@/features/verification/types";

import { getVerificationDocument } from "../api/adminVerificationsApi";
import type { VerificationDocument } from "../types";

import styles from "./DocumentViewer.module.css";

interface DocumentViewerProps {
  verificationId: number;
  documents: VerificationDocument[];
}

interface DocumentPreviewProps {
  verificationId: number;
  document: VerificationDocument;
}

interface LoadedDocument {
  url: string;
  contentType: string;
}

// Etichetele documentelor de verificare.
const DOCUMENT_LABELS: Record<DocumentKind, string> = {
  ID_FRONT: "Carte de identitate – față",
  ID_BACK: "Carte de identitate – verso",
  LAND_REGISTRY: "Extras de carte funciară",
};

const ALLOWED_CONTENT_TYPES = [
  "image/jpeg",
  "image/png",
  "application/pdf",
];

// Incarca si afiseaza temporar documentul selectat.
function DocumentPreview({
                           verificationId,
                           document,
                         }: DocumentPreviewProps) {
  const [preview, setPreview] =
    useState<LoadedDocument | null>(null);

  const [error, setError] =
    useState<string | null>(null);

  const documentId = document.id;

  useEffect(() => {
    const controller = new AbortController();

    let objectUrl: string | null = null;

    // Solicita documentul prin endpoint-ul autentificat.
    async function loadDocument() {
      try {
        const blob = await getVerificationDocument(
          verificationId,
          documentId,
          controller.signal,
        );

        if (controller.signal.aborted) {
          return;
        }

        const contentType = blob.type
          .split(";")[0]
          .trim()
          .toLowerCase();

        if (!ALLOWED_CONTENT_TYPES.includes(contentType)) {
          setError(
            "Formatul documentului nu este acceptat.",
          );
          return;
        }

        objectUrl = URL.createObjectURL(blob);

        setPreview({
          url: objectUrl,
          contentType,
        });
      } catch (error) {
        if (controller.signal.aborted) {
          return;
        }

        const status = getApiErrorStatus(error);

        if (status === 403) {
          setError(
            "Nu ai permisiunea de a accesa acest document.",
          );
        } else if (status === 404 || status === 410) {
          setError(
            "Documentul nu mai este disponibil.",
          );
        } else {
          setError(
            getApiErrorMessage(
              error,
              "Documentul nu a putut fi încărcat.",
            ),
          );
        }
      }
    }

    void loadDocument();

    // Anuleaza cererea si elibereaza URL-ul temporar.
    return () => {
      controller.abort();

      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [verificationId, documentId]);

  if (error) {
    return (
      <p className={styles.error} role="alert">
        {error}
      </p>
    );
  }

  if (!preview) {
    return (
      <div className={styles.loading}>
        <Spinner size="lg" />

        <p>Se încarcă documentul...</p>
      </div>
    );
  }

  return (
    <div className={styles.preview}>
      <h3 className={styles.previewTitle}>
        {DOCUMENT_LABELS[document.kind]}
      </h3>

      {preview.contentType === "application/pdf" ? (
        <iframe
          src={preview.url}
          title={DOCUMENT_LABELS[document.kind]}
          className={styles.pdf}
          referrerPolicy="no-referrer"
          sandbox=""
        />
      ) : (
        <div className={styles.imageContainer}>
          <Image
            src={preview.url}
            alt={DOCUMENT_LABELS[document.kind]}
            fill
            unoptimized
            sizes="(max-width: 768px) 100vw, 900px"
            className={styles.image}
          />
        </div>
      )}
    </div>
  );
}

// Gestioneaza selectarea si vizualizarea documentelor.
export function DocumentViewer({
                                 verificationId,
                                 documents,
                               }: DocumentViewerProps) {
  const [selectedDocumentId, setSelectedDocumentId] =
    useState<number | null>(null);

  const selectedDocument = documents.find(
    (document) => document.id === selectedDocumentId,
  );

  // Selecteaza documentul sau inchide previzualizarea.
  function handleSelectDocument(documentId: number) {
    setSelectedDocumentId((current) =>
      current === documentId ? null : documentId,
    );
  }

  return (
    <section className={styles.card}>
      <div className={styles.header}>
        <h2 className={styles.title}>
          Documente încărcate
        </h2>

        <p className={styles.description}>
          Selectează un document pentru a verifica
          informațiile furnizate de proprietar.
        </p>
      </div>

      <div className={styles.notice}>
        <strong>Documente confidențiale</strong>

        <p>
          Aceste documente conțin date personale.
          Utilizează-le exclusiv în scopul verificării.
          Accesarea documentelor este înregistrată
          în istoricul verificării.
        </p>
      </div>

      {documents.length === 0 ? (
        <p className={styles.empty}>
          Nu există documente disponibile pentru
          această verificare.
        </p>
      ) : (
        <ul className={styles.documentList}>
          {documents.map((document) => {
            const isSelected =
              selectedDocumentId === document.id;

            return (
              <li
                key={document.id}
                className={styles.documentItem}
              >
                <div className={styles.documentInfo}>
                  <span className={styles.documentName}>
                    {DOCUMENT_LABELS[document.kind]}
                  </span>

                  <span className={styles.documentType}>
                    {document.contentType ===
                    "application/pdf"
                      ? "Document PDF"
                      : "Imagine"}
                  </span>
                </div>

                <Button
                  variant="secondary"
                  size="sm"
                  aria-expanded={isSelected}
                  onClick={() =>
                    handleSelectDocument(document.id)
                  }
                >
                  {isSelected
                    ? "Închide"
                    : "Vizualizează"}
                </Button>
              </li>
            );
          })}
        </ul>
      )}

      {selectedDocument && (
        <DocumentPreview
          key={`${verificationId}-${selectedDocument.id}`}
          verificationId={verificationId}
          document={selectedDocument}
        />
      )}
    </section>
  );
}
