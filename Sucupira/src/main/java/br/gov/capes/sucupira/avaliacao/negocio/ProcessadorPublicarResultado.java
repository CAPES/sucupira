package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por publicar os resultados
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorPublicarResultado extends ProcessadorSucupira{
	
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	@EJB
	private ProcessadorPropostaMinterDinter processadorMinterDinter;
	
	@EJB
	private ProcessadorSituacaoAvaliacaoPrograma processadorPrograma;
	
	/**
	 * Cadastra a disponibilidade das fichas
	 * 
	 * @param lista
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrar(List<AbstractFichaAvaliacao> lista, Date dataPublicacao) throws DAOException, NegocioException{
		
		for(AbstractFichaAvaliacao l : lista){
			
			if(l.getPreenchimentoFicha().isSelecionado()){
				getGenericDao().updateFields(	FichaAvaliacaoPreenchida.class, 
												l.getPreenchimentoFicha().getId(), 
												new String[]{"dataDisponivel",  "dsUsuarioUltimaAlteracao", "dhUltimaAlteracao"}, 
												new Object[]{dataPublicacao, getUsuarioLogado().getLogin(), new Date()});
				
				if(l.isAvaliacaoCursosNovos()){
					FichaAvaliacaoProposta fap = (FichaAvaliacaoProposta) l;
					
					processadorProposta.atualizarSituacao(fap.getProposta(), TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO);
				} else if(l.isAvaliacaoMinterDinter()){
					FichaAvaliacaoMinterDinter fmd = (FichaAvaliacaoMinterDinter) l;
					fmd.getProposta().setDataPublicacao(dataPublicacao);
					
					processadorMinterDinter.atualizarSituacao(fmd.getProposta(), TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO);
				} else if (l.isAvaliacaoPrograma()) {
					EtapaAvaliacao etapa = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(l.getPreenchimentoFicha().getId());
					
					AvaliacaoPrograma avaliacaoPrograma = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma) l).getPrograma().getId(), 
							etapa.getPeriodoAvaliacao().getId());
					
					processadorPrograma.atualizarSituacao(avaliacaoPrograma, new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_ANALISE), "");
				}
				
			}
		}
	}
	
	public void cadastrarReconsideracao(List<AbstractFichaAvaliacao> lista, Date dataPublicacao) throws DAOException, NegocioException{
		
		for(AbstractFichaAvaliacao l : lista){
			
			getGenericDao().updateFields(	Reconsideracao.class, 
											l.getPreenchimentoFicha().getReconsideracao().getId(), 
											new String[]{"dataDisponivel",  "dsUsuarioUltimaAlteracao", "dhUltimaAlteracao"}, 
											new Object[]{dataPublicacao, getUsuarioLogado().getLogin(), new Date()});
			
			if(l instanceof FichaAvaliacaoProposta){
				FichaAvaliacaoProposta fap = (FichaAvaliacaoProposta) l;
				
				processadorProposta.atualizarSituacao(fap.getProposta(), TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO);
			} else if(l instanceof FichaAvaliacaoMinterDinter){
				FichaAvaliacaoMinterDinter fmd = (FichaAvaliacaoMinterDinter) l;
				fmd.getProposta().setDataPublicacao(dataPublicacao);
				
				processadorMinterDinter.atualizarSituacao(fmd.getProposta(), TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO);
			} else if(l instanceof FichaAvaliacaoPrograma){
				FichaAvaliacaoPrograma favalprog = (FichaAvaliacaoPrograma) l;
				
				processadorPrograma.atualizarSituacao(favalprog.getAvaliacaoPrograma(), new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_RECONSIDERACAO), "");
			}
		}
	}
	
}
