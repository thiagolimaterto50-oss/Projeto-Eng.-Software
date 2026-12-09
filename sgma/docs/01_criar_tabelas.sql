-- 1. Cria o banco de apresentação e as tabelas do SGMA.
CREATE DATABASE IF NOT EXISTS `sgma_apresentacao`
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `sgma_apresentacao`;

CREATE TABLE IF NOT EXISTS `usuario` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ativo` bit(1) NOT NULL,
  `email` varchar(180) NOT NULL,
  `nome` varchar(120) NOT NULL,
  `senhaHash` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK4tdehxj7dh8ghfc68kbwbsbll` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `administrador` (
  `id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_administrador_usuario` FOREIGN KEY (`id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `cliente` (
  `documento` varchar(30) NOT NULL,
  `telefone` varchar(30) DEFAULT NULL,
  `id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqbtojabrw7aq3x6buylb48coi` (`documento`),
  CONSTRAINT `FKc3su85u2uiowlhahitpowhtvo` FOREIGN KEY (`id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `aeronave` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ativa` bit(1) NOT NULL,
  `fabricante` varchar(80) NOT NULL,
  `justificativaVinculo` varchar(1000) DEFAULT NULL,
  `matricula` varchar(12) NOT NULL,
  `matriculaAtiva` varchar(12) DEFAULT NULL,
  `modelo` varchar(80) NOT NULL,
  `cliente_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK9h4sw5x05k29qv517ih1wa6nx` (`matriculaAtiva`),
  KEY `FK8y0ch00106kxoynobist6u9i` (`cliente_id`),
  CONSTRAINT `FK8y0ch00106kxoynobist6u9i` FOREIGN KEY (`cliente_id`) REFERENCES `cliente` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `gestorsolicitacoes` (
  `id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `FKcky5hqgd341c9yrowfa71up0m` FOREIGN KEY (`id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `alteracaovinculo` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `dataHora` datetime(6) NOT NULL,
  `justificativa` varchar(1000) NOT NULL,
  `aeronave_id` bigint(20) NOT NULL,
  `autor_id` bigint(20) NOT NULL,
  `clienteAnterior_id` bigint(20) NOT NULL,
  `clienteNovo_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKe7jfg3rf44fa9umd4x6apwfgg` (`aeronave_id`),
  KEY `FKleta8mwp0b5em694ct5c9kfvx` (`autor_id`),
  KEY `FKcjqkd2bjue8c90xmbrbm2jqnj` (`clienteAnterior_id`),
  KEY `FKfcx0ly9t53tmm7s5ou0ong4yp` (`clienteNovo_id`),
  CONSTRAINT `FKcjqkd2bjue8c90xmbrbm2jqnj` FOREIGN KEY (`clienteAnterior_id`) REFERENCES `cliente` (`id`),
  CONSTRAINT `FKe7jfg3rf44fa9umd4x6apwfgg` FOREIGN KEY (`aeronave_id`) REFERENCES `aeronave` (`id`),
  CONSTRAINT `FKfcx0ly9t53tmm7s5ou0ong4yp` FOREIGN KEY (`clienteNovo_id`) REFERENCES `cliente` (`id`),
  CONSTRAINT `FKleta8mwp0b5em694ct5c9kfvx` FOREIGN KEY (`autor_id`) REFERENCES `gestorsolicitacoes` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `responsavelconfirmacao` (
  `id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `FKdlo9ia6cd6aoi1ey5e44rjtdn` FOREIGN KEY (`id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `solicitacao` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `anexo` varchar(255) DEFAULT NULL,
  `dataHoraAbertura` datetime(6) NOT NULL,
  `dataHoraEncaminhamento` datetime(6) DEFAULT NULL,
  `descricao` varchar(2000) NOT NULL,
  `descricaoEncaminhamento` varchar(2000) DEFAULT NULL,
  `motivoCancelamento` varchar(1000) DEFAULT NULL,
  `observacoesTriagem` varchar(2000) DEFAULT NULL,
  `situacao` enum('ABERTA','AGUARDANDO_INFORMACAO','APROVADA','CANCELADA','CONCLUIDA','EM_ANALISE','ENCAMINHADA','ORCAMENTO_ENVIADO','RECUSADA') NOT NULL,
  `tipoServico` enum('INSPECAO','MODIFICACAO','OUTRO','REPARO') NOT NULL,
  `versaoRegistro` bigint(20) NOT NULL,
  `aeronave_id` bigint(20) NOT NULL,
  `cliente_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK4s775y8ylksqtpa6or7ynj4gn` (`aeronave_id`),
  KEY `FKdjpkof56h7ibvwg8p7japm6y4` (`cliente_id`),
  CONSTRAINT `FK4s775y8ylksqtpa6or7ynj4gn` FOREIGN KEY (`aeronave_id`) REFERENCES `aeronave` (`id`),
  CONSTRAINT `FKdjpkof56h7ibvwg8p7japm6y4` FOREIGN KEY (`cliente_id`) REFERENCES `cliente` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `anexo` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conteudo` longblob NOT NULL,
  `nome` varchar(180) NOT NULL,
  `tipo` varchar(80) NOT NULL,
  `solicitacao_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdc9t8okimx8k3o2lcxop546m1` (`solicitacao_id`),
  CONSTRAINT `FKq9ekxn5va1i27mj79nxqm8ubl` FOREIGN KEY (`solicitacao_id`) REFERENCES `solicitacao` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `complemento` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `dataHoraPergunta` datetime(6) NOT NULL,
  `dataHoraResposta` datetime(6) DEFAULT NULL,
  `pergunta` varchar(2000) NOT NULL,
  `resposta` varchar(2000) DEFAULT NULL,
  `solicitacao_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK7ng3og8mk9890dbdbvh4vfo47` (`solicitacao_id`),
  CONSTRAINT `FK7ng3og8mk9890dbdbvh4vfo47` FOREIGN KEY (`solicitacao_id`) REFERENCES `solicitacao` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `confirmacao` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `dataHoraRegistro` datetime(6) NOT NULL,
  `dataRealizacaoInformada` date NOT NULL,
  `referencia` varchar(500) DEFAULT NULL,
  `responsavel_id` bigint(20) NOT NULL,
  `solicitacao_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK3rcqkgolj4kc0s8jd6vdqyk66` (`solicitacao_id`),
  KEY `FK3mcdyrpncekft7k1fovcrvphg` (`responsavel_id`),
  CONSTRAINT `FK3mcdyrpncekft7k1fovcrvphg` FOREIGN KEY (`responsavel_id`) REFERENCES `responsavelconfirmacao` (`id`),
  CONSTRAINT `FKbjyi7aw1c1m5091qucahencr7` FOREIGN KEY (`solicitacao_id`) REFERENCES `solicitacao` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `eventohistorico` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `dataHora` datetime(6) NOT NULL,
  `descricao` varchar(2000) NOT NULL,
  `situacaoAnterior` enum('ABERTA','AGUARDANDO_INFORMACAO','APROVADA','CANCELADA','CONCLUIDA','EM_ANALISE','ENCAMINHADA','ORCAMENTO_ENVIADO','RECUSADA') DEFAULT NULL,
  `situacaoNova` enum('ABERTA','AGUARDANDO_INFORMACAO','APROVADA','CANCELADA','CONCLUIDA','EM_ANALISE','ENCAMINHADA','ORCAMENTO_ENVIADO','RECUSADA') NOT NULL,
  `autor_id` bigint(20) NOT NULL,
  `solicitacao_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKg5cv1st215nolyal54y4e5we8` (`autor_id`),
  KEY `FKah859lfe3s3dah0oye0hofa8d` (`solicitacao_id`),
  CONSTRAINT `FKah859lfe3s3dah0oye0hofa8d` FOREIGN KEY (`solicitacao_id`) REFERENCES `solicitacao` (`id`),
  CONSTRAINT `FKg5cv1st215nolyal54y4e5we8` FOREIGN KEY (`autor_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `orcamento` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `dataHoraDecisao` datetime(6) DEFAULT NULL,
  `dataHoraEnvio` datetime(6) NOT NULL,
  `dataValidade` date NOT NULL,
  `decisao` enum('APROVADO','PENDENTE','RECUSADO') NOT NULL,
  `descricaoServico` varchar(2000) NOT NULL,
  `valorTotal` decimal(12,2) NOT NULL,
  `versao` int(11) NOT NULL,
  `vigente` bit(1) NOT NULL,
  `decisor_id` bigint(20) DEFAULT NULL,
  `elaborador_id` bigint(20) NOT NULL,
  `solicitacao_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKau0bds2h0in02d6gb3hjbuhy6` (`solicitacao_id`,`versao`),
  KEY `FKhbhgvj9a4yetesafosvx1twiu` (`decisor_id`),
  KEY `FK8nfv38nftbq5w0upeuhscqvao` (`elaborador_id`),
  CONSTRAINT `FK8nfv38nftbq5w0upeuhscqvao` FOREIGN KEY (`elaborador_id`) REFERENCES `gestorsolicitacoes` (`id`),
  CONSTRAINT `FKhbhgvj9a4yetesafosvx1twiu` FOREIGN KEY (`decisor_id`) REFERENCES `cliente` (`id`),
  CONSTRAINT `FKlpo4ja94nh31urkewyp341564` FOREIGN KEY (`solicitacao_id`) REFERENCES `solicitacao` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
