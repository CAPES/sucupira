package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.TreeSet;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Dados necessários para geração de um relatório contendo participante externo
 * 
 * @author Jusabe Samuel
 *
 */
public class ParticipanteRelatorioDto extends PessoaRelatorioDto {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome da Instituição de Ensino de origem */
	public String nomeIesOrigem;
	
	/** Indica a sigla da Instituição de Ensino de origem */
	public String siglaIesOrigem;
	
	/** Indica o país da Instituição de Ensino de origem */
	public String paisIesOrigem;
	
	/** Indica os tipos de participação */
	public List<TipoParticipacaoParticipanteRelatorioDto> tiposParticipacao;
	
	/**
	 * Recupera os nomes e as siglas da Instituição de Ensino de origem
	 * 
	 * @return
	 */
	public String getNomeSiglaIesOrigem(){
		
		if(nomeIesOrigem == null && siglaIesOrigem == null)
			return "";
		
		if(siglaIesOrigem != null)
			return nomeIesOrigem + " (" + siglaIesOrigem +")";
		else
			return nomeIesOrigem;
	}
	
	/**
	 * Retorna os nomes do tipo de participação
	 * @return
	 */
	public String getNomesTiposParticipacao(){
		TreeSet<String> tree = new TreeSet<String>();
		if(ValidatorUtil.isNotEmpty(tiposParticipacao)){
			for(TipoParticipacaoParticipanteRelatorioDto tipo : tiposParticipacao){
				tree.add(tipo.nome);
			}
		}
		return StringUtil.join(tree, ",");
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ParticipanteRelatorioDto){
			if(this.id != 0)
				return ((ParticipanteRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNomeIesOrigem() {
		return nomeIesOrigem;
	}

	public void setNomeIesOrigem(String nomeIesOrigem) {
		this.nomeIesOrigem = nomeIesOrigem;
	}

	public String getSiglaIesOrigem() {
		return siglaIesOrigem;
	}

	public void setSiglaIesOrigem(String siglaIesOrigem) {
		this.siglaIesOrigem = siglaIesOrigem;
	}

	public String getPaisIesOrigem() {
		return paisIesOrigem;
	}

	public void setPaisIesOrigem(String paisIesOrigem) {
		this.paisIesOrigem = paisIesOrigem;
	}

	public List<TipoParticipacaoParticipanteRelatorioDto> getTiposParticipacao() {
		return tiposParticipacao;
	}

	public void setTiposParticipacao(
			List<TipoParticipacaoParticipanteRelatorioDto> tiposParticipacao) {
		this.tiposParticipacao = tiposParticipacao;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Participante Externo: "+nome);
		addTextoLabelConteudo("Abreviatura", abreviatura);
		addTextoLabelConteudo("Nacionalidade", nacionalidade);
		addTextoLabelConteudo(	new String[]{"Data de Nascimento", "Sexo"},  
								new Object[]{dataNascimento, getDsSexo()});
		
		addTextoLabelConteudo("E-mail", email);
		
		addTextoLabelConteudo(	new String[]{"Tipo de Documento", "Número do Documento"},  
								new Object[]{tipoDocumento, TipoIdentificadorRegistrado.formatarDocumento(numeroDocumento, idTipoDocumento)});
		
		addTextoLabelConteudo("País do Documento", paisDocumento);
		addTextoLabelConteudo("Instituição de Origem", getNomeSiglaIesOrigem());
		addTextoLabelConteudo("País da Instituição de Origem", paisIesOrigem);
		
		if(ValidatorUtil.isNotEmpty(dataTitulacao)) {
			addQuebraLinha();
			addSubTitulo("Titulação");
			addTextoLabelConteudo(	new String[]{"Nível", "Ano da Titulação"},  
									new Object[]{nivelTitulacao, CalendarUtil.getAno(dataTitulacao)});
			addTextoLabelConteudo("Área de Conhecimento", areaConhecimentoTitulo);
			addTextoLabelConteudo("Instituição", nomeIesTitulo);
			addTextoLabelConteudo("País da Instituição", paisIesTitulo);
		}
		
		addQuebraLinha();
		addTabela(	"Tipos de Participação", 
					new String[]{"Nome", "Período"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"nome", "periodo"}, tiposParticipacao));
		
	}
}
