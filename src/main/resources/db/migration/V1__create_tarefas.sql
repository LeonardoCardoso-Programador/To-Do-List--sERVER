CREATE TABLE tarefas (
                         id BIGSERIAL PRIMARY KEY,
                         titulo VARCHAR(255),
                         descricao VARCHAR(255),
                         concluida BOOLEAN NOT NULL DEFAULT FALSE,
                         data_criacao DATE
);