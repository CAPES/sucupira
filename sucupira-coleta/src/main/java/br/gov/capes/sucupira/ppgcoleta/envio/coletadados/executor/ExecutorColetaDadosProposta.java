package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPropostaPrograma;

/**
 * Executor responsável por extrair as informações da proposta do programa para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosProposta extends AbstractExecutorColetaDados{

	@Inject
	private FormularioMetadadoProgramaDao formularioDao;
	
	@Inject
	private ConteudoMetadadoDao conteudoDao;
	
	@Override
	public void executarColetaDados() {
		
		FormularioMetadadoPrograma formulario = formularioDao.findProjetadoColetaOnline(getAnoBaseCalendario(), 0, getIdModalidade(),isProgramaEmRede(),isProgramaFormacao());
		
		if(isNotEmpty(formulario) && isNotEmpty(formulario.getMetadados())){
			
			for(MetadadosPrograma m : formulario.getMetadados()){
				HashMap<Long, List<ConteudoMetadado>> mapConteudo = conteudoDao.findByDetalhesProgramaMap(m.getDetalhesMetadadoPrograma(), getIdPrograma());
				
				for(DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()){
					
					List<ConteudoMetadado> conteudos = mapConteudo.get(d.getId());
					if(isNotEmpty(conteudos)){

						for(ConteudoMetadado c : conteudos){
							
							AddPropostaPrograma addPropostaPrograma = coletarItemPropostaPrograma(m, d, c);

							getDadosEnvioColeta().getListaAddPropostaPrograma().add(addPropostaPrograma);
							
						}
						
					}
					
					
				}
			}
			
		}
		
	}

	/**
	 * Coleta os dados dos itens de metadado de um programa
	 * @param metadadosPrograma
	 * @param detalheMetadado
	 * @param conteudoMetadado
	 * @return
	 */
	public AddPropostaPrograma coletarItemPropostaPrograma(MetadadosPrograma metadadosPrograma, DetalheMetadadoPrograma detalheMetadado, ConteudoMetadado conteudoMetadado) {
		AddPropostaPrograma addPropostaPrograma = new AddPropostaPrograma();
		addPropostaPrograma.setIdItemMetadado(metadadosPrograma.getId());
		addPropostaPrograma.setOrdemItemMetadado(metadadosPrograma.getNrOrdemApresentacao());
		addPropostaPrograma.setItemMetadado(metadadosPrograma.getNmItemPropostaPrograma());
		addPropostaPrograma.setIdDetalheItemMetadado(detalheMetadado.getId());
		addPropostaPrograma.setOrdemDetalheItemMetadado(detalheMetadado.getNrOrdemApresentacao());
		addPropostaPrograma.setDetalheItemMetadado(detalheMetadado.getNmDetalheMetadadoPrograma());
		addPropostaPrograma.setIdConteudoMetadado(conteudoMetadado.getId());
		addPropostaPrograma.setConteudoMetadado(conteudoMetadado.getVlConteudoMetadado());
		return addPropostaPrograma;
	}

}
