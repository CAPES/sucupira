package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;

/**
 * Entidade responsável pela criação da estrutura de relatório de Metadados
 * 
 * @author Taeko Elias
 *
 */
public class MetadadosRelatorioBuilder extends AbstractComponentSucupiraReport {

	private Map<MetadadosPrograma, List<PropostaConteudoMetadado>> conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 */
	public MetadadosRelatorioBuilder(Map<MetadadosPrograma, List<PropostaConteudoMetadado>> conteudo) {
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("INFORMAÇÕES ADICIONAIS");
		addQuebraLinha();
		
		if(ValidatorUtil.isNotEmpty(conteudo)){
			for(Entry<MetadadosPrograma,List<PropostaConteudoMetadado>> dados : conteudo.entrySet()){

				addTopicoSecao(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(dados.getKey().getNmItemPropostaPrograma())));
				
				for(PropostaConteudoMetadado propMeta : dados.getValue()){
					
					addSubTopicoSecao(propMeta.getDetalhe().getNmDetalheMetadadoPrograma());
					
					String conteudoDetalhe = StringUtil.unescapeHTML(StringUtil.stripHtmlTags(propMeta.getConteudo()));
					if(conteudoDetalhe == null) {
						conteudoDetalhe = "-";
						addTexto(conteudoDetalhe);
					}else if("  ".equals(conteudoDetalhe)){
						conteudoDetalhe = "Dados não Informados.";
						addTextoItalico(conteudoDetalhe);
					} else {
						addTexto(conteudoDetalhe);
					}

				}
				
				addQuebraLinha();

			}
		}
		
		addQuebraPagina();
	}

}
