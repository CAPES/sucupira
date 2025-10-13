package br.gov.capes.sucupira.coletaonline.validador;

import java.util.List;

import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;

@Named
public class PropostaProgramaValidador {

	public void validaMetadadosPrograma(MetadadosPrograma metadadosAtivo) throws NegocioException {
		
		ListaMensagens lista = new ListaMensagens();
		
		List<DetalheMetadadoPrograma> detalhes = (List<DetalheMetadadoPrograma>) metadadosAtivo.getDetalhesMetadadoPrograma();
			
		for (DetalheMetadadoPrograma detalheMetadadoPrograma : detalhes) {
			
			if(detalheMetadadoPrograma.isInHabilitaConteudo()){
				if(detalheMetadadoPrograma.isInRespostaSim()){
					
					if(((detalheMetadadoPrograma.getConteudoMetadadoAtual().getVlConteudoMetadado().replaceAll("\\n|\\r", "")).length() - 4) > 
					detalheMetadadoPrograma.getQtCaracteres()){
						lista.addErro("O conteúdo da proposta ultrapassou o limite estabelecido pelo campo.");
						break;
					}
				}
			}
			
			else if( detalheMetadadoPrograma.getConteudoMetadadoAtual().getVlConteudoMetadado()!= null 
					&& (detalheMetadadoPrograma.getConteudoMetadadoAtual().getVlConteudoMetadado().replaceAll("\\n|\\r", "")).length() > detalheMetadadoPrograma.getQtCaracteres()) {
				detalheMetadadoPrograma.getConteudoMetadadoAtual().getVlConteudoMetadado().length();
					lista.addErro("O conteúdo da proposta ultrapassou o limite estabelecido pelo campo.");
					break;
			}
		}
	
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void validaCadastro(ConteudoMetadado conteudo) throws NegocioException {
		if(ValidatorUtil.isEmpty(conteudo.getPrograma())) {
			throw new NegocioException("Nenhum programa foi informado para a Proposta de Programa.");
		}
	}
}
