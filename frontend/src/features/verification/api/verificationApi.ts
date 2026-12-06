import { httpClient } from "@/shared/api/httpClient";

import type {
  MyVerification,
  SubmitIdentityRequest,
  SubmitPropertyRequest,
} from "../types";

export const verificationApi = {
  // Obtine situatia verificarilor proprietarului.
  async getMyVerification(): Promise<MyVerification> {
    const response = await httpClient.get<MyVerification>(
      "/verifications/me"
    );

    return response.data;
  },

  // Trimite documentele de identitate si consimtamantul.
  async submitIdentity(
    request: SubmitIdentityRequest
  ): Promise<void> {
    const formData = new FormData();

    formData.append("idFront", request.idFront);
    formData.append("idBack", request.idBack);
    formData.append("consent", String(request.consent));

    await httpClient.post(
      "/verifications/identity",
      formData
    );
  },

  // Trimite extrasul de carte funciara pentru un anunt.
  async submitProperty(
    request: SubmitPropertyRequest
  ): Promise<void> {
    const formData = new FormData();

    formData.append("landRegistry", request.landRegistry);

    await httpClient.post(
      `/verifications/listings/${request.listingId}`,
      formData
    );
  },

  // Solicita stergerea documentelor unei verificari.
  async deleteDocuments(
    verificationId: number
  ): Promise<void> {
    await httpClient.delete(
      `/verifications/${verificationId}/documents`
    );
  },
};
