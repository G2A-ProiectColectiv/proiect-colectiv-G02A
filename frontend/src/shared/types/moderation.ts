/** Motivele de blocare si de stergere alese de admin (`BlockReason` din backend), comune anunturilor si cererilor. */
export type BlockReason =
  "FAKE_CONTENT" | "DUPLICATE" | "OFFENSIVE" | "PHOTOS_NOT_MATCHING" | "OTHER";

export const BLOCK_REASON_LABELS: Record<BlockReason, string> = {
  FAKE_CONTENT: "Conținut fals",
  DUPLICATE: "Duplicat",
  OFFENSIVE: "Conținut ofensator",
  PHOTOS_NOT_MATCHING: "Poze care nu aparțin anunțului",
  OTHER: "Altul",
};

export const BLOCK_REASONS = Object.keys(BLOCK_REASON_LABELS) as BlockReason[];

/** Corpul `POST /api/admin/.../{id}/block`. Comentariul e optional. */
export interface BlockContentRequest {
  reason: BlockReason;
  comment?: string;
}

/** Corpul `DELETE /api/admin/.../{id}`. Motivul e obligatoriu. */
export interface DeleteContentRequest {
  reason: BlockReason;
}
