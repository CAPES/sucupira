package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio;

import br.gov.capes.arq.dominio.PersistDB;

public interface StatusMigracaoNotificacao {

	public void notificaValorStatusMigracao(Class<? extends PersistDB> clazz, long origem, long destino);
}
