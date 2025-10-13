package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ResultadoAnaliseIaDto {

	private AbstractFichaAvaliacao ficha;
	
	private String modeleAnalise;
	
	private boolean analiseConcluida;
	
	private Date ultimaAtualizacao;
	
	private String ocorrencias;
	
	private String classificacoes;
	
	private Integer priorizacaoMax;
	
	private Integer priorizacaoMedia;
	
	private Integer priorizacaoMediana;
	
	private String erros;
	
	private boolean solicitacaoLida;

	private static final Logger LOG = LoggerFactory.getLogger(ResultadoAnaliseIaDto.class);

	public ResultadoAnaliseIaDto(AbstractFichaAvaliacao ficha) {
		this.ficha = ficha;
	}
	
	public AbstractFichaAvaliacao getFicha() {
		return ficha;
	}

	public void setFicha(AbstractFichaAvaliacao ficha) {
		this.ficha = ficha;
	}

	public String getModeleAnalise() {
		return modeleAnalise;
	}

	public void setModeleAnalise(String modeleAnalise) {
		this.modeleAnalise = modeleAnalise;
	}
	
	public boolean isAnaliseConcluida() {
		return analiseConcluida;
	}
	
	public void setAnaliseConcluida(boolean analiseConcluida) {
		this.analiseConcluida = analiseConcluida;
	}
	
	public Date getUltimaAtualizacao() {
		return ultimaAtualizacao;
	}

	public void setUltimaAtualizacao(Date ultimaAtualizacao) {
		this.ultimaAtualizacao = ultimaAtualizacao;
	}

	public String getOcorrencias() {
		return ocorrencias;
	}

	public void setOcorrencias(String ocorrencias) {
		this.ocorrencias = ocorrencias;
	}

	public String getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(String classificacoes) {
		this.classificacoes = classificacoes;
	}

	public Integer getPriorizacaoMedia() {
		return priorizacaoMedia;
	}

	public void setPriorizacaoMedia(Integer priorizacao) {
		this.priorizacaoMedia = priorizacao;
	}

	public Integer getPriorizacaoMediana() {
		return priorizacaoMediana;
	}
	
	public void setPriorizacaoMediana(Integer priorizacaoMediana) {
		this.priorizacaoMediana = priorizacaoMediana;
	}
	
	public void setErros(String erros) {
		this.erros = erros;
	}
	
	public String getErros() {
		return erros;
	}
	
	public Integer getPriorizacaoMax() {
		return priorizacaoMax;
	}

	public void setPriorizacaoMax(Integer priorizacaoMax) {
		this.priorizacaoMax = priorizacaoMax;
	}

	public boolean isSolicitacaoLida() {
		return solicitacaoLida;
	}

	public void setSolicitacaoLida(boolean solicitacaoLida) {
		this.solicitacaoLida = solicitacaoLida;
	}

	public boolean hasErrors() {
		if (erros != null && !erros.isEmpty()) {
			return erros.contains("true");
		}
		return false;
	}
	
	public String getOutputClassificacoes() {
		if (classificacoes != null) {
			Set<String> itens = new TreeSet<>(Arrays.asList(classificacoes.split(",")));
			return StringUtil.geraStringUnicaSeparadaPorVirgula(new ArrayList<>(itens));
		}
			
		return "Não informado";
	}
	
	public Set<String> getOutputOcorrencias() {
		if (ocorrencias != null && !ocorrencias.isEmpty()) {
			ObjectMapper mapper = new ObjectMapper();
			try {
				List<String> list = mapper.readValue(ocorrencias, new TypeReference<List<String>>() {});
				return new TreeSet<String>(list);
			} catch (IOException e) {
				LOG.error("Erro ao mapear as ocorrências.", e);
			}
		}
			
		return new TreeSet<>();
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((ficha == null) ? 0 : ficha.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ResultadoAnaliseIaDto other = (ResultadoAnaliseIaDto) obj;
		if (ficha == null) {
			if (other.ficha != null)
				return false;
		} else if (!ficha.equals(other.ficha))
			return false;
		return true;
	}
	
}
