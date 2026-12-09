-- 2. Executar depois de 01_criar_tabelas.sql para carregar os dados de demonstração.
-- A carga preserva os registros existentes ao ser executada novamente.
USE `sgma_apresentacao`;
SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO `usuario` (`id`, `ativo`, `email`, `nome`, `senhaHash`) VALUES
  (1,0x01,'operador@sgma.com.br','Gestor','$2a$10$mDdyIGaYn5NgZuCBOR17S.LA0yHP7QdgBNE7HURXPqSWQHk5Zs3j6'),
  (2,0x01,'confirmacao@sgma.com.br','Responsável','$2a$10$YnPoxQH.DTuaMditf3KH7e5OL1uyMAQpLeL5ufWC4yPY3eWwPX6pG'),
  (3,0x01,'cliente@sgma.com.br','Cliente demonstração','$2a$10$N0kZA2gOovJVS93GaWI7e.caOnIvwKgnTwHwWwvQcCbJyL1yFtNkm'),
  (4,0x01,'laura.tavares@sgma.com.br','Laura Nogueira Tavares','$2a$10$v1shu7Y5q.giyWd9xiCELeczCNuA7PLw/oH9E5PFOU0FGKuAO94z2'),
  (5,0x01,'marcos.azevedo@sgma.com.br','Marcos Vinícius Azevedo','$2a$10$/e.lL.mGPJIdBqV6IO0I0OANLvcxe6C7f4XmkQsLT4LZeQ1N06jyO'),
  (6,0x01,'renata.lima@sgma.com.br','Renata Albuquerque Lima','$2a$10$ZJjl9pFS3sfeyP3owtrfke95cvAzqFbxqySRV2QZZ4ibnC7u86WN2'),
  (7,0x01,'pedro.siqueira@sgma.com.br','Pedro Henrique Siqueira','$2a$10$sLy6Ur6y3MgxZsfPIoNfM.AP2EimC8HdhB/kNVa2kwTXyY7Y1Akgm'),
  (8,0x01,'camila.ribeiro@sgma.com.br','Camila Duarte Ribeiro','$2a$10$euoSQE4ye2y5JhryoOVgtuI8/lwgnh/MCkxbS8wt4qPifX3NAgmA.')
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `cliente` (`documento`, `telefone`, `id`) VALUES
  ('DEMO-LOGIN','',3),
  ('DOC-DEMO-0001','',4),
  ('DOC-DEMO-0002','',5),
  ('DOC-DEMO-0003','',6),
  ('DOC-DEMO-0004','',7),
  ('DOC-DEMO-0005','',8)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `aeronave` (`id`, `ativa`, `fabricante`, `justificativaVinculo`, `matricula`, `matriculaAtiva`, `modelo`, `cliente_id`) VALUES
  (1,0x01,'Embraer',NULL,'PT-LOGIN','PT-LOGIN','Demonstração',3),
  (2,0x01,'Cessna',NULL,'PT-DMA','PT-DMA','172S',3),
  (3,0x01,'Piper',NULL,'PT-DMB','PT-DMB','PA-28',3),
  (4,0x01,'Cessna',NULL,'DEMO-101','DEMO-101','182T Skylane',3),
  (5,0x01,'Embraer',NULL,'DEMO-102','DEMO-102','Phenom 300E',3),
  (6,0x01,'Piper',NULL,'DEMO-103','DEMO-103','Archer LX',3),
  (7,0x01,'Cessna',NULL,'DEMO-104','DEMO-104','172 Skyhawk',4),
  (8,0x01,'Piper',NULL,'DEMO-105','DEMO-105','PA-44 Seminole',4),
  (9,0x01,'Embraer',NULL,'DEMO-106','DEMO-106','Praetor 600',5),
  (10,0x01,'Cessna',NULL,'DEMO-107','DEMO-107','208 Caravan',5),
  (11,0x01,'Piper',NULL,'DEMO-108','DEMO-108','M600',6),
  (12,0x01,'Cessna',NULL,'DEMO-109','DEMO-109','182T Skylane',7),
  (13,0x01,'Embraer',NULL,'DEMO-110','DEMO-110','Phenom 300E',8)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `gestorsolicitacoes` (`id`) VALUES
  (1)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `responsavelconfirmacao` (`id`) VALUES
  (2)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `solicitacao` (`id`, `anexo`, `dataHoraAbertura`, `dataHoraEncaminhamento`, `descricao`, `descricaoEncaminhamento`, `motivoCancelamento`, `observacoesTriagem`, `situacao`, `tipoServico`, `versaoRegistro`, `aeronave_id`, `cliente_id`) VALUES
  (1,NULL,'2026-12-08 00:40:33.000000',NULL,'Demonstração: inspeção periódica da aeronave.',NULL,NULL,NULL,'ABERTA','INSPECAO',0,2,3),
  (2,NULL,'2026-12-08 00:40:33.000000',NULL,'Demonstração: avaliação do sistema de iluminação.',NULL,NULL,NULL,'ABERTA','REPARO',0,3,3),
  (3,NULL,'2026-12-08 00:40:34.000000',NULL,'Solicito inspeção periódica e conferência da documentação para agendar a próxima operação.',NULL,NULL,NULL,'EM_ANALISE','INSPECAO',0,4,3),
  (4,NULL,'2026-12-08 00:40:34.000000',NULL,'A iluminação de leitura da cabine apresenta falhas intermitentes.',NULL,NULL,NULL,'ORCAMENTO_ENVIADO','REPARO',0,5,3),
  (5,NULL,'2026-12-08 00:40:34.000000',NULL,'Gostaria de avaliar a instalação de portas USB para os passageiros.',NULL,NULL,NULL,'AGUARDANDO_INFORMACAO','MODIFICACAO',0,6,3),
  (6,NULL,'2026-12-08 00:40:34.000000',NULL,'Peço a conferência de registros e a inspeção de recebimento da aeronave.',NULL,NULL,NULL,'EM_ANALISE','INSPECAO',0,7,4),
  (7,NULL,'2026-12-08 00:40:34.000000',NULL,'A trava do compartimento de bagagem está difícil de acionar.',NULL,NULL,'Aguardar a disponibilidade da aeronave para avaliação na oficina.','EM_ANALISE','REPARO',0,8,4),
  (8,NULL,'2026-12-08 00:40:34.000000',NULL,'Solicito proposta para renovar o revestimento dos assentos da cabine.',NULL,NULL,NULL,'APROVADA','MODIFICACAO',1,9,5),
  (9,NULL,'2026-12-08 00:40:34.000000',NULL,'Preciso reagendar a entrada da aeronave na oficina por mudança na escala de voos.',NULL,'O atendimento será solicitado novamente após a definição da escala.',NULL,'CANCELADA','OUTRO',0,10,5),
  (10,NULL,'2026-12-08 00:40:34.000000',NULL,'Solicito avaliação de desgaste no acabamento do compartimento de bagagem.',NULL,NULL,NULL,'RECUSADA','REPARO',1,11,6),
  (11,NULL,'2026-12-08 00:40:34.000000','2026-12-08 00:40:34.000000','Solicito inspeção programada antes de retornar a aeronave à operação.','Atendimento encaminhado à equipe da oficina.',NULL,NULL,'CONCLUIDA','INSPECAO',1,12,7),
  (12,NULL,'2026-12-08 00:40:34.000000','2026-12-08 00:40:34.000000','O acionamento elétrico de um assento da cabine apresenta falha.','Aeronave recebida pela oficina. Aguardando confirmação do serviço.',NULL,NULL,'ENCAMINHADA','REPARO',1,13,8)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `complemento` (`id`, `dataHoraPergunta`, `dataHoraResposta`, `pergunta`, `resposta`, `solicitacao_id`) VALUES
  (1,'2026-12-08 00:40:34.000000',NULL,'Quantos pontos de recarga deseja incluir na proposta?',NULL,5)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `confirmacao` (`id`, `dataHoraRegistro`, `dataRealizacaoInformada`, `referencia`, `responsavel_id`, `solicitacao_id`) VALUES
  (1,'2026-12-08 00:40:34.000000','2026-12-08','OS-DEMO-0109',2,11)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `eventohistorico` (`id`, `dataHora`, `descricao`, `situacaoAnterior`, `situacaoNova`, `autor_id`, `solicitacao_id`) VALUES
  (1,'2026-12-08 00:40:33.000000','Solicitação aberta.',NULL,'ABERTA',3,1),
  (2,'2026-12-08 00:40:33.000000','Solicitação aberta.',NULL,'ABERTA',3,2),
  (3,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',3,3),
  (4,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,3),
  (5,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',3,4),
  (6,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,4),
  (7,'2026-12-08 00:40:34.000000','Orçamento v1 enviado.','EM_ANALISE','ORCAMENTO_ENVIADO',1,4),
  (8,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',3,5),
  (9,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,5),
  (10,'2026-12-08 00:40:34.000000','Complemento solicitado.','EM_ANALISE','AGUARDANDO_INFORMACAO',1,5),
  (11,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',4,6),
  (12,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,6),
  (13,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',4,7),
  (14,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,7),
  (15,'2026-12-08 00:40:34.000000','Observações de triagem atualizadas.','EM_ANALISE','EM_ANALISE',1,7),
  (16,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',5,8),
  (17,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,8),
  (18,'2026-12-08 00:40:34.000000','Orçamento v1 enviado.','EM_ANALISE','ORCAMENTO_ENVIADO',1,8),
  (19,'2026-12-08 00:40:34.000000','Orçamento v1 aprovado.','ORCAMENTO_ENVIADO','APROVADA',5,8),
  (20,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',5,9),
  (21,'2026-12-08 00:40:34.000000','Cancelamento: O atendimento será solicitado novamente após a definição da escala.','ABERTA','CANCELADA',5,9),
  (22,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',6,10),
  (23,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,10),
  (24,'2026-12-08 00:40:34.000000','Orçamento v1 enviado.','EM_ANALISE','ORCAMENTO_ENVIADO',1,10),
  (25,'2026-12-08 00:40:34.000000','Orçamento v1 recusado.','ORCAMENTO_ENVIADO','RECUSADA',6,10),
  (26,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',7,11),
  (27,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,11),
  (28,'2026-12-08 00:40:34.000000','Orçamento v1 enviado.','EM_ANALISE','ORCAMENTO_ENVIADO',1,11),
  (29,'2026-12-08 00:40:34.000000','Orçamento v1 aprovado.','ORCAMENTO_ENVIADO','APROVADA',7,11),
  (30,'2026-12-08 00:40:34.000000','Serviço encaminhado.','APROVADA','ENCAMINHADA',1,11),
  (31,'2026-12-08 00:40:34.000000','Realização do serviço confirmada.','ENCAMINHADA','CONCLUIDA',2,11),
  (32,'2026-12-08 00:40:34.000000','Solicitação aberta.',NULL,'ABERTA',8,12),
  (33,'2026-12-08 00:40:34.000000','Análise iniciada.','ABERTA','EM_ANALISE',1,12),
  (34,'2026-12-08 00:40:34.000000','Orçamento v1 enviado.','EM_ANALISE','ORCAMENTO_ENVIADO',1,12),
  (35,'2026-12-08 00:40:34.000000','Orçamento v1 aprovado.','ORCAMENTO_ENVIADO','APROVADA',8,12),
  (36,'2026-12-08 00:40:34.000000','Serviço encaminhado.','APROVADA','ENCAMINHADA',1,12)
ON DUPLICATE KEY UPDATE `id` = `id`;

INSERT INTO `orcamento` (`id`, `dataHoraDecisao`, `dataHoraEnvio`, `dataValidade`, `decisao`, `descricaoServico`, `valorTotal`, `versao`, `vigente`, `decisor_id`, `elaborador_id`, `solicitacao_id`) VALUES
  (1,NULL,'2026-12-08 00:40:34.000000','2027-01-07','PENDENTE','Avaliação da iluminação interna e orçamento de peças e mão de obra.',4850.00,1,0x01,NULL,1,4),
  (2,'2026-12-08 00:40:34.000000','2026-12-08 00:40:34.000000','2027-01-07','APROVADO','Fornecimento de materiais para revestimento e mão de obra.',42900.00,1,0x01,5,1,8),
  (3,'2026-12-08 00:40:34.000000','2026-12-08 00:40:34.000000','2027-01-07','RECUSADO','Serviço de acabamento interno e substituição de itens danificados.',3200.00,1,0x01,6,1,10),
  (4,'2026-12-08 00:40:34.000000','2026-12-08 00:40:34.000000','2027-01-07','APROVADO','Inspeção programada e conferência de registros.',6750.00,1,0x01,7,1,11),
  (5,'2026-12-08 00:40:34.000000','2026-12-08 00:40:34.000000','2027-01-07','APROVADO','Avaliação do assento e substituição do componente necessário.',8300.00,1,0x01,8,1,12)
ON DUPLICATE KEY UPDATE `id` = `id`;

-- Conta administrativa exclusiva da base de apresentação.
INSERT INTO usuario (ativo, email, nome, senhaHash)
SELECT b'1', 'admin@sgma.com.br', 'Administrador', '$2a$10$ZOosLhOEIcHIrdPgHGdB3Ok18TCVsNgJ2v2k/hg7K.1c8wvMsZ88u'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'admin@sgma.com.br');

INSERT INTO administrador (id)
SELECT LAST_INSERT_ID() WHERE ROW_COUNT() = 1;

COMMIT;
