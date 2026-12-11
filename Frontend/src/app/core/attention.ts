export const ATTENTION_TYPES = [
  { id: 1, prefix: 'AC', label: 'Atención al cliente' },
  { id: 2, prefix: 'PS', label: 'Pago de servicio' },
  { id: 3, prefix: 'CS', label: 'Cambio de servicio' },
  { id: 4, prefix: 'CP', label: 'Cambio de forma de pago' },
  { id: 5, prefix: 'CC', label: 'Cancelación de contrato' },
];

const STATUS_LABELS: Record<string, string> = {
  SOL: 'Solicitado',
  CUR: 'En curso',
  FIN: 'Finalizado',
};

export function attentionTypeLabel(id: number): string {
  return ATTENTION_TYPES.find((type) => type.id === id)?.label ?? `Tipo ${id}`;
}

export function attentionStatusLabel(status: string | null): string {
  return status ? (STATUS_LABELS[status] ?? status) : 'Sin atender';
}
