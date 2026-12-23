-- Tarefas antigas eram apenas de teste e nao tem dono: removidas para permitir NOT NULL
DELETE FROM tarefas;

ALTER TABLE tarefas
    ADD COLUMN usuario_id BIGINT NOT NULL;

ALTER TABLE tarefas
    ADD CONSTRAINT fk_tarefas_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id);

CREATE INDEX idx_tarefas_usuario_id ON tarefas (usuario_id);
