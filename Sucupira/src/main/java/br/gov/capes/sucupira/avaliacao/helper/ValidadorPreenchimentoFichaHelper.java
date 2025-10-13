package br.gov.capes.sucupira.avaliacao.helper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.AbstractSucupiraHelper;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.avaliacao.dao.GrupoConceitoDao;
import br.gov.capes.sucupira.avaliacao.dominio.ConfiguracaoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;

/**
 * Helper responsável por validar as regras sobre o preenchimento de ficha de avaliação e reconsideração
 * 
 * @author taekob
 *
 */
@Named
public class ValidadorPreenchimentoFichaHelper extends AbstractSucupiraHelper {

	/**
	 * Regras utilizadas para construção do conjunto de validações
	 * 
	   a) Considerando os aspectos gerais e aqueles preconizados nos respectivos documentos de área, 
	   	  deve-se considerar enquanto orientação geral que:
		i. O programa com conceito “Insuficiente” no Quesito 1, “Proposta do Programa”, poderá alcançar no máximo nota 2, 
		   e com conceito “Fraco” poderá alcançar no máximo nota 3.
		ii. O menor valor dentre as notas obtidas pelo programa nos Quesitos 3 e 4 (“quesitos centrais”) 
		   definirá os limites da nota final a lhe ser atribuída.
		
	   c) Proposta de recomendação para nota 4
		A concessão da nota 4 será possível para Programas que tenham alcançado, no mínimo, conceito “Bom” em pelo menos três quesitos, 
		incluindo, necessariamente, os Quesitos 3 e 4.
		
	   d) Proposta de recomendação para nota 5
		Para obter a nota final 5, o programa deverá obter “Muito Bom” em pelo menos quatro dos cinco quesitos existentes, 
		entre os quais terão que figurar necessariamente os quesitos 3 e 4. 
		A nota 5 é a nota máxima admitida para programas que ofereçam apenas mestrado;
		
	   e) para notas 6 e 7
		As notas 6 e 7 serão reservadas exclusivamente para os programas com doutorado 
		que obtiveram nota final 5 e conceitos “Muito Bom” em todos os quesitos da ficha de avaliação 
		• Nota 6: predomínio do conceito “Muito Bom” nos itens de todos os quesitos da ficha de avaliação, 
		  mesmo com eventual conceito “Bom” em alguns itens;
		• Nota 7: conceito “Muito Bom” em todos os itens de todos os quesitos da ficha de avaliação;
	 * 
	 */
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ValidadorPreenchimentoFichaHelper.class);
	
	private static final Long QUESITO_PROPOSTA_PROGRAMA = 1l;
	private static final Long QUESITO_3 = 3l;
	private static final Long QUESITO_4 = 4l;
	
	private static final String CONCEITO_MB = "MB";
	private static final String CONCEITO_B = "B";
	private static final String CONCEITO_F = "F";
	private static final String CONCEITO_I = "I";
	
	/**
	 * Valida e retorna uma lista de mensagens relacionadas as regras do preenchimento da avaliação
	 * @param fichaPrograma
	 * @return
	 */
	public ListaMensagens validaPreenchimentoFichaAvaliacaoPrograma(FichaAvaliacaoPrograma fichaPrograma){
		ListaMensagens mensagens = new ListaMensagens();
		String nomePrograma = fichaPrograma.getPrograma().getDescricao();
		FichaAvaliacaoPreenchida preenchimento = fichaPrograma.getPreenchimentoFicha();
		
		Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos = getDao(GrupoConceitoDao.class).findAll();
		Map<Long,FichaPreenchidaQuesito> mapaQuesitos = new HashMap<Long,FichaPreenchidaQuesito>();
		for (FichaPreenchidaQuesito quesito : preenchimento.getPreenchimentoQuesitos()){
			mapaQuesitos.put(quesito.getQuesitoFicha().getOrdem(), quesito);
		}
		
		/**
		   O programa com conceito “Insuficiente” no Quesito 1, “Proposta do Programa”, poderá alcançar no máximo nota 2, 
		   e com conceito “Fraco” poderá alcançar no máximo nota 3.
		 */
		if (mapaQuesitos.containsKey(QUESITO_PROPOSTA_PROGRAMA)){
			if(ValidatorUtil.isNotEmpty(mapaQuesitos.get(QUESITO_PROPOSTA_PROGRAMA).getConceitoComissao())){
				FichaPreenchidaQuesito quesito = mapaQuesitos.get(QUESITO_PROPOSTA_PROGRAMA);
				Map<String,ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
				
				if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_I)) && 
						quesito.getConceitoComissao().equals(mapaConceito.get(CONCEITO_I)) && 
						preenchimento.getNota() > 2){
					
					try {
						ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_INSUFICIENTE_QUESITO_1);
						if (parametro.isAtivo())
							mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
					} catch (DAOException e) {
						LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_INSUFICIENTE_QUESITO_1, e);
					}
					
				}
				
				if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_F)) && 
						quesito.getConceitoComissao().equals(mapaConceito.get(CONCEITO_F)) && 
						preenchimento.getNota() > 3){
					try {
						ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_FRACO_QUESITO_1);
						if (parametro.isAtivo())
							mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
					} catch (DAOException e) {
						LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_FRACO_QUESITO_1, e);
					}
				}
			}
		}
		
		/**
		   A concessão da nota 4 será possível para Programas que tenham alcançado, no mínimo, conceito “Bom” em pelo menos três quesitos, 
		   incluindo, necessariamente, os Quesitos 3 e 4.
		 */
		if (mapaQuesitos.containsKey(QUESITO_3) && mapaQuesitos.containsKey(QUESITO_4)) {
			if (preenchimento.getNota() == 4 && !atendeRegraNota4(mapaQuesitos, mapaConceitos)){
				try {
					ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_4);
					if (parametro.isAtivo())
						mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
				} catch (DAOException e) {
					LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_4, e);
				}
			}
			
			/**
			   Para obter a nota final 5, o programa deverá obter “Muito Bom” em pelo menos quatro dos cinco quesitos existentes, 
			   entre os quais terão que figurar necessariamente os quesitos 3 e 4.
			 */
			if (preenchimento.getNota() == 5 && !atendeRegraNota5(mapaQuesitos, mapaConceitos)){
				try {
					ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_5);
					if (parametro.isAtivo())
						mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
				} catch (DAOException e) {
					LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_5, e);
				}
			}
			
			/**
				As notas 6 e 7 serão reservadas exclusivamente para os programas com doutorado 
				que obtiveram nota final 5 e conceitos “Muito Bom” em todos os quesitos da ficha de avaliação 
				• Nota 6: predomínio do conceito “Muito Bom” nos itens de todos os quesitos da ficha de avaliação, 
				  mesmo com eventual conceito “Bom” em alguns itens;
			 */
			if (preenchimento.getNota() == 6){
				
				if(ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getCursos())){
					if (fichaPrograma.getPrograma().mapCursosGrauId().containsKey(GrauAcademico.DOUTORADO)){
						
						if (!atendeRegraNota6(new ArrayList<FichaPreenchidaQuesito>(mapaQuesitos.values()), mapaConceitos)){
							try {
								ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_6);
								if (parametro.isAtivo())
									mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
							} catch (DAOException e) {
								LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_6, e);
							}
						}
					
					} else {
						try {
							ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_6_7);
							if (parametro.isAtivo())
								mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
						} catch (DAOException e) {
							LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_6_7, e);
						}
					}
				}
			}
			
			/**
			 * Nota 7: conceito “Muito Bom” em todos os itens de todos os quesitos da ficha de avaliação;
			 */
			if (preenchimento.getNota() == 7){
				
				if(ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getCursos())){
					
					if (fichaPrograma.getPrograma().mapCursosGrauId().containsKey(GrauAcademico.DOUTORADO)){
						
						if (!atendeRegraNota7(new ArrayList<FichaPreenchidaQuesito>(mapaQuesitos.values()), mapaConceitos)){
							try {
								ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_7);
								if (parametro.isAtivo())
									mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
							} catch (DAOException e) {
								LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_7, e);
							}
						}
						
					} else {
						try {
							ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_6_7);
							if (parametro.isAtivo())
								mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
						} catch (DAOException e) {
							LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_6_7, e);
						}
					}
				}
			}
		}
		
		return mensagens;
	}
	
	/**
	 * Valida e retorna uma lista de mensagens relacionadas as regras do preenchimento da reconsideração
	 * @param fichaPrograma
	 * @return
	 */
	public ListaMensagens validaPreenchimentoReconsideracaoFichaAvaliacaoPrograma(FichaAvaliacaoPrograma fichaPrograma){
		ListaMensagens mensagens = new ListaMensagens();
		String nomePrograma = fichaPrograma.getPrograma().getDescricao();
		Reconsideracao reconsideracao = fichaPrograma.getPreenchimentoFicha().getReconsideracao();
		
		Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos = getDao(GrupoConceitoDao.class).findAll();
		Map<Long,FichaPreenchidaQuesito> mapaQuesitos = new HashMap<Long,FichaPreenchidaQuesito>();
		for (FichaPreenchidaQuesito quesito : fichaPrograma.getPreenchimentoFicha().getPreenchimentoQuesitos()){
			mapaQuesitos.put(quesito.getQuesitoFicha().getOrdem(), quesito);
		}
		
		/**
		   O programa com conceito “Insuficiente” no Quesito 1, “Proposta do Programa”, poderá alcançar no máximo nota 2, 
		   e com conceito “Fraco” poderá alcançar no máximo nota 3.
		 */
		if (mapaQuesitos.containsKey(QUESITO_PROPOSTA_PROGRAMA)) {
			if (ValidatorUtil.isNotEmpty(mapaQuesitos.get(QUESITO_PROPOSTA_PROGRAMA).getConceitoComissao())) {
				FichaPreenchidaQuesito quesito = mapaQuesitos.get(QUESITO_PROPOSTA_PROGRAMA);
				Map<String, ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(
						mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));

				if (ValidatorUtil.isNotEmpty(quesito.getConceitoReconsideracao())) {
					if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_I))
							&& quesito.getConceitoReconsideracao().equals(mapaConceito.get(CONCEITO_I))
							&& reconsideracao.getNotaMestrado() > 2) {

						try {
							ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance()
									.getObjetoParametro(ParametrosGeraisAvaliacao.MSG_INSUFICIENTE_QUESITO_1);
							if (parametro.isAtivo())
								mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
						} catch (DAOException e) {
							LOGGER.error(
									"Recuperar o parametro - " + ParametrosGeraisAvaliacao.MSG_INSUFICIENTE_QUESITO_1,
									e);
						}

					}
				}
				if (ValidatorUtil.isNotEmpty(quesito.getConceitoReconsideracao())) {
					if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_F))
							&& quesito.getConceitoReconsideracao().equals(mapaConceito.get(CONCEITO_F))
							&& reconsideracao.getNotaMestrado() > 3) {
						try {
							ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance()
									.getObjetoParametro(ParametrosGeraisAvaliacao.MSG_FRACO_QUESITO_1);
							if (parametro.isAtivo())
								mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
						} catch (DAOException e) {
							LOGGER.error("Recuperar o parametro - " + ParametrosGeraisAvaliacao.MSG_FRACO_QUESITO_1, e);
						}
					}
				}
			}
		}
		
		/**
		   A concessão da nota 4 será possível para Programas que tenham alcançado, no mínimo, conceito “Bom” em pelo menos três quesitos, 
		   incluindo, necessariamente, os Quesitos 3 e 4.
		 */
		if (mapaQuesitos.containsKey(QUESITO_3) && mapaQuesitos.containsKey(QUESITO_4)) {
			if (reconsideracao.getNotaMestrado() == 4 && !atendeRegraNota4Reconsideracao(mapaQuesitos, mapaConceitos)){
				try {
					ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_4);
					if (parametro.isAtivo())
						mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
				} catch (DAOException e) {
					LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_4, e);
				}
			}
			
			/**
			   Para obter a nota final 5, o programa deverá obter “Muito Bom” em pelo menos quatro dos cinco quesitos existentes, 
			   entre os quais terão que figurar necessariamente os quesitos 3 e 4.
			 */
			if (reconsideracao.getNotaMestrado() == 5 && !atendeRegraNota5Reconsideracao(mapaQuesitos, mapaConceitos)){
				try {
					ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_5);
					if (parametro.isAtivo())
						mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
				} catch (DAOException e) {
					LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_5, e);
				}
			}
			
			/**
				As notas 6 e 7 serão reservadas exclusivamente para os programas com doutorado 
				que obtiveram nota final 5 e conceitos “Muito Bom” em todos os quesitos da ficha de avaliação 
				• Nota 6: predomínio do conceito “Muito Bom” nos itens de todos os quesitos da ficha de avaliação, 
				  mesmo com eventual conceito “Bom” em alguns itens;
			 */
			if (reconsideracao.getNotaMestrado() == 6){
				
				if(ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getCursos())){
					if (fichaPrograma.getPrograma().mapCursosGrauId().containsKey(GrauAcademico.DOUTORADO)){
						
						if (!atendeRegraNota6Reconsideracao(new ArrayList<FichaPreenchidaQuesito>(mapaQuesitos.values()), mapaConceitos)){
							try {
								ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_6);
								if (parametro.isAtivo())
									mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
							} catch (DAOException e) {
								LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_6, e);
							}
						}
					
					} else {
						try {
							ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_6_7);
							if (parametro.isAtivo())
								mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
						} catch (DAOException e) {
							LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_6_7, e);
						}
					}
				}
			}
			
			/**
			 * Nota 7: conceito “Muito Bom” em todos os itens de todos os quesitos da ficha de avaliação;
			 */
			if (reconsideracao.getNotaMestrado() == 7){
				
				if(ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getCursos())){
					
					if (fichaPrograma.getPrograma().mapCursosGrauId().containsKey(GrauAcademico.DOUTORADO)){
						
						if (!atendeRegraNota7Reconsideracao(new ArrayList<FichaPreenchidaQuesito>(mapaQuesitos.values()), mapaConceitos)){
							try {
								ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_7);
								if (parametro.isAtivo())
									mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
							} catch (DAOException e) {
								LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_7, e);
							}
						}
						
					} else {
						try {
							ConfiguracaoAvaliacao parametro = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.MSG_NOTA_6_7);
							if (parametro.isAtivo())
								mensagens.addWarning(nomePrograma + " - " + parametro.getValor());
						} catch (DAOException e) {
							LOGGER.error("Recuperar o parametro - "+ParametrosGeraisAvaliacao.MSG_NOTA_6_7, e);
						}
					}
				}
			}
		}
		
		return mensagens;
	}
	
	private Map<String,ItemGrupoConceito> mapaConceitoGrupo(List<ItemGrupoConceito> listaItens){
		Map<String,ItemGrupoConceito> mapaConceito = new HashMap<String,ItemGrupoConceito>();
		mapaConceito.put(CONCEITO_MB, new ItemGrupoConceito());
		mapaConceito.put(CONCEITO_B, new ItemGrupoConceito());
		mapaConceito.put(CONCEITO_F, new ItemGrupoConceito());
		mapaConceito.put(CONCEITO_I, new ItemGrupoConceito());
		
		List<ItemGrupoConceito> listaTemp = (List<ItemGrupoConceito>) CloneUtil.cloneCloneable(listaItens);
		
		if (listaTemp.size()>=4){
			Collections.sort(listaTemp);
	
			mapaConceito.put(CONCEITO_MB, listaTemp.remove(listaTemp.size()-1));
			mapaConceito.put(CONCEITO_B, listaTemp.remove(listaTemp.size()-1));
			
			if (listaTemp.get(0).getValorItem() == 0)
				listaTemp.remove(0);
			
			mapaConceito.put(CONCEITO_I, listaTemp.remove(0));
			if (!listaTemp.isEmpty())
				mapaConceito.put(CONCEITO_F, listaTemp.remove(0));
		}
		
		return mapaConceito;
	}
	
	private boolean atendeRegraQuesitoMBom(FichaPreenchidaQuesito quesito, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos) {
		
		if (ValidatorUtil.isNotEmpty(quesito.getConceitoComissao()) && mapaConceitos.containsKey(quesito.getQuesitoFicha().getGrupo())){
			Map<String,ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_MB)) && !quesito.getConceitoComissao().equals(mapaConceito.get(CONCEITO_MB))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraQuesitoMBomReconsideracao(FichaPreenchidaQuesito quesito, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos) {
		
		if (ValidatorUtil.isNotEmpty(quesito.getConceitoReconsideracao()) && mapaConceitos.containsKey(quesito.getQuesitoFicha().getGrupo())){
			Map<String,ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_MB)) && !quesito.getConceitoReconsideracao().equals(mapaConceito.get(CONCEITO_MB))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraQuesitoBom(FichaPreenchidaQuesito quesito, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos) {
		
		if (ValidatorUtil.isNotEmpty(quesito.getConceitoComissao()) && mapaConceitos.containsKey(quesito.getQuesitoFicha().getGrupo())){
			Map<String,ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_B)) && !quesito.getConceitoComissao().equals(mapaConceito.get(CONCEITO_B))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraQuesitoBomReconsideracao(FichaPreenchidaQuesito quesito, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos) {
		
		if (ValidatorUtil.isNotEmpty(quesito.getConceitoReconsideracao()) && mapaConceitos.containsKey(quesito.getQuesitoFicha().getGrupo())){
			Map<String,ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_B)) && !quesito.getConceitoReconsideracao().equals(mapaConceito.get(CONCEITO_B))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraItemBom(FichaPreencItemQuesito item, Map<String,ItemGrupoConceito> mapaConceito) {
		if (ValidatorUtil.isNotEmpty(item.getAvaliacao())){
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_B)) && !item.getAvaliacao().equals(mapaConceito.get(CONCEITO_B))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraItemBomReconsideracao(FichaPreencItemQuesito item, Map<String,ItemGrupoConceito> mapaConceito) {
		if (ValidatorUtil.isNotEmpty(item.getAvaliacaoReconsideracao())){
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_B)) && !item.getAvaliacaoReconsideracao().equals(mapaConceito.get(CONCEITO_B))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraItemMuitoBom(FichaPreencItemQuesito item, Map<String,ItemGrupoConceito> mapaConceito) {
		if (ValidatorUtil.isNotEmpty(item.getAvaliacao())){
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_MB)) && !item.getAvaliacao().equals(mapaConceito.get(CONCEITO_MB))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraItemMuitoBomReconsideracao(FichaPreencItemQuesito item, Map<String,ItemGrupoConceito> mapaConceito) {
		if (ValidatorUtil.isNotEmpty(item.getAvaliacaoReconsideracao())){
			if (ValidatorUtil.isNotEmpty(mapaConceito.get(CONCEITO_MB)) && !item.getAvaliacaoReconsideracao().equals(mapaConceito.get(CONCEITO_MB))){
				return false;
			}
		}
		return true;
	}
	
	private boolean atendeRegraNota4(Map<Long,FichaPreenchidaQuesito> mapaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){

		if ((atendeRegraQuesitoBom(mapaQuesitos.get(QUESITO_3), mapaConceitos) || atendeRegraQuesitoMBom(mapaQuesitos.get(QUESITO_3), mapaConceitos)) 
				&& (atendeRegraQuesitoBom(mapaQuesitos.get(QUESITO_4), mapaConceitos) || atendeRegraQuesitoMBom(mapaQuesitos.get(QUESITO_4), mapaConceitos))){

			for (Entry<Long, FichaPreenchidaQuesito> pares : mapaQuesitos.entrySet()){
				if (pares.getKey() != QUESITO_3 && pares.getKey() != QUESITO_4){
					
					if (atendeRegraQuesitoBom(pares.getValue(), mapaConceitos) || atendeRegraQuesitoMBom(pares.getValue(), mapaConceitos)){
						return true;
					}
				}
			}
			
		}
		
		return false;
	}

	private boolean atendeRegraNota4Reconsideracao(Map<Long,FichaPreenchidaQuesito> mapaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){

		if ((atendeRegraQuesitoBomReconsideracao(mapaQuesitos.get(QUESITO_3), mapaConceitos) || atendeRegraQuesitoMBomReconsideracao(mapaQuesitos.get(QUESITO_3), mapaConceitos)) 
				&& (atendeRegraQuesitoBomReconsideracao(mapaQuesitos.get(QUESITO_4), mapaConceitos) || atendeRegraQuesitoMBomReconsideracao(mapaQuesitos.get(QUESITO_4), mapaConceitos))){

			for (Entry<Long, FichaPreenchidaQuesito> pares : mapaQuesitos.entrySet()){
				if (pares.getKey() != QUESITO_3 && pares.getKey() != QUESITO_4){
					
					if (atendeRegraQuesitoBomReconsideracao(pares.getValue(), mapaConceitos) || atendeRegraQuesitoMBomReconsideracao(pares.getValue(), mapaConceitos)){
						return true;
					}
				}
			}
			
		}
		
		return false;
	}
	
	private boolean atendeRegraNota5(Map<Long,FichaPreenchidaQuesito> mapaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){
		if (atendeRegraQuesitoMBom(mapaQuesitos.get(QUESITO_3), mapaConceitos) && atendeRegraQuesitoMBom(mapaQuesitos.get(QUESITO_4), mapaConceitos)){
			
			int qAtendeNota5 = 0;
			for (Entry<Long, FichaPreenchidaQuesito> pares : mapaQuesitos.entrySet()){
				if (pares.getKey() != QUESITO_3 && pares.getKey() != QUESITO_4){
					
					if (atendeRegraQuesitoMBom(pares.getValue(), mapaConceitos)){
						qAtendeNota5++;
					}
				}
			}
			
			return qAtendeNota5 >= 2;
			
		}
		
		return false;
	}
	
	private boolean atendeRegraNota5Reconsideracao(Map<Long,FichaPreenchidaQuesito> mapaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){

		if (atendeRegraQuesitoMBomReconsideracao(mapaQuesitos.get(QUESITO_3), mapaConceitos) && atendeRegraQuesitoMBomReconsideracao(mapaQuesitos.get(QUESITO_4), mapaConceitos)){
			
			int qAtendeNota5 = 0;
			for (Entry<Long, FichaPreenchidaQuesito> pares : mapaQuesitos.entrySet()){
				if (pares.getKey() != QUESITO_3 && pares.getKey() != QUESITO_4){
					
					if (atendeRegraQuesitoMBomReconsideracao(pares.getValue(), mapaConceitos)){
						qAtendeNota5++;
					}
				}
			}
			
			return qAtendeNota5 >= 2;
			
		}
		
		return false;
	}
	
	private boolean atendeRegraNota6(List<FichaPreenchidaQuesito> listaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){
		int numBom = 0;
		int numMBom = 0;
		int numItens = 0;
		for (FichaPreenchidaQuesito quesito : listaQuesitos){
			Map<String, ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(quesito.getPreenchimentoItens())){
				numItens += quesito.getPreenchimentoItens().size();
				for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()){
					if (atendeRegraItemMuitoBom(item, mapaConceito)){
						numMBom++;
					} else if (atendeRegraItemBom(item, mapaConceito)) {
						numBom++;
					} else {
						return false;
					}
				}
			}
		}
		
		if (numItens == (numBom + numMBom)){
			// Margem de aceitação de itens 'BOM' será de 20%
			int porcentagemBom = Math.round((numBom*100)/numItens);
			if (porcentagemBom > 20)
				return false;
			
		} else {
			return false;
		}
		
		return true;
	}
	
	private boolean atendeRegraNota6Reconsideracao(List<FichaPreenchidaQuesito> listaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){
		int numBom = 0;
		int numMBom = 0;
		int numItens = 0;
		for (FichaPreenchidaQuesito quesito : listaQuesitos){
			Map<String, ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(quesito.getPreenchimentoItens())){
				numItens += quesito.getPreenchimentoItens().size();
				for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()){
					if (atendeRegraItemMuitoBomReconsideracao(item, mapaConceito)){
						numMBom++;
					} else if (atendeRegraItemBomReconsideracao(item, mapaConceito)) {
						numBom++;
					} else {
						return false;
					}
				}
			}
		}
		
		if (numItens == (numBom + numMBom)){
			// Margem de aceitação de itens 'BOM' será de 20%
			int porcentagemBom = Math.round((numBom*100)/numItens);
			if (porcentagemBom > 20)
				return false;
			
		} else {
			return false;
		}
		
		return true;
	}
	
	private boolean atendeRegraNota7(List<FichaPreenchidaQuesito> listaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){
		for (FichaPreenchidaQuesito quesito : listaQuesitos){
			Map<String, ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(quesito.getPreenchimentoItens())){
				for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()){
					if (!atendeRegraItemMuitoBom(item, mapaConceito)){
						return false;
					}
				}
			}
		}
		
		return true;
	}
	
	private boolean atendeRegraNota7Reconsideracao(List<FichaPreenchidaQuesito> listaQuesitos, Map<GrupoConceito, List<ItemGrupoConceito>> mapaConceitos){
		for (FichaPreenchidaQuesito quesito : listaQuesitos){
			Map<String, ItemGrupoConceito> mapaConceito = mapaConceitoGrupo(mapaConceitos.get(quesito.getQuesitoFicha().getGrupo()));
			if (ValidatorUtil.isNotEmpty(quesito.getPreenchimentoItens())){
				for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()){
					if (!atendeRegraItemMuitoBomReconsideracao(item, mapaConceito)){
						return false;
					}
				}
			}
		}
		
		return true;
	}
}
