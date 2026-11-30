-- Necessária para registrar várias intervenções no mesmo acompanhamento.
-- Aplicar uma vez, após aprovação no banco compartilhado.
ALTER TABLE acompanhamento ADD COLUMN historico_intervencoes JSON NULL;
