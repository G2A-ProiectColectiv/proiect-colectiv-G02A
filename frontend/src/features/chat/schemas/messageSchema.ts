import { z } from "zod";

export const MESSAGE_MAX_LENGTH = 2000;

/** Textul se trimite neschimbat; verificăm doar să nu fie gol sau prea lung (CHAT-05). */
export const messageSchema = z.object({
  body: z
    .string()
    .max(MESSAGE_MAX_LENGTH, `Mesajul poate avea cel mult ${MESSAGE_MAX_LENGTH} de caractere.`)
    .refine((value) => value.trim().length > 0, "Scrie un mesaj."),
});
