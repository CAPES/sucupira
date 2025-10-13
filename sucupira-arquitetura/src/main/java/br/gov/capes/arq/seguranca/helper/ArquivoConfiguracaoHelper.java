package br.gov.capes.arq.seguranca.helper;

import java.io.FileInputStream;
import java.util.Properties;

import com.google.common.base.Throwables;

public class ArquivoConfiguracaoHelper {

	private Properties configuracoes;
	
	public ArquivoConfiguracaoHelper(String arquivo) {
		try {
			configuracoes = new Properties();
			configuracoes.load(new FileInputStream(System.getProperty("arquivos") + "/" + arquivo));
		} catch (Exception e) {
			Throwables.propagate(e);
		}
	}

	public Properties getConfiguracoes() {
		return configuracoes;
	}

	public void setConfiguracoes(Properties configuracoes) {
		this.configuracoes = configuracoes;
	}
	
}
