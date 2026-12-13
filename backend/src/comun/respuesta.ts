// Todas las respuestas correctas tienen la forma { success: true, data, message } (igual que el POS)
import type { Response } from 'express';

// status es 200, o 201 cuando se crea algo
export function responder(res: Response, data: unknown, message: string, status = 200): void {
  res.status(status).json({ success: true, data, message });
}
