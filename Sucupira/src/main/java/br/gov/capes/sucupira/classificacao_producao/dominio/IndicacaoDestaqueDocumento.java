package br.gov.capes.sucupira.classificacao_producao.dominio;

import br.gov.capes.arq.dominio.PersistDBLog;

public interface IndicacaoDestaqueDocumento<T extends AbstractIndicacaoDestaqueProducao> extends PersistDBLog {

	public T getIndicacaoDestaqueProducao();

	public void setIndicacaoDestaqueProducao(T indicacaoDestaqueProducao);

	public String getNomeDocumento();

	public void setNomeDocumento(String nomeDocumento);

	public Long getIdDocumento();

	public void setIdDocumento(Long idDocumento);
}
