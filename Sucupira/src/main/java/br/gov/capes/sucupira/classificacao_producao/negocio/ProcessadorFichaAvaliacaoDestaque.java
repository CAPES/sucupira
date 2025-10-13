package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.concurrent.Future;

import javax.annotation.Resource;
import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.classificacao_producao.relatorio.RelatorioFichaClassificacaoDestaque;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorFichaAvaliacaoDestaque extends ProcessadorSucupira {

	@Inject
	private EnvioArquivoService service;
	
	@Resource
	private UserTransaction userTransaction;
	
	public void cadastrar(FichaAvaliacaoDestaque ficha, FichaAvaliacaoDestaque fichaBanco) throws DAOException {
		
		if (ficha.getId() > 0)
			removerItensPareceresQuesitos(ficha, fichaBanco);
		else
			ficha.setAtivo(true);
		
		salvarDocumento(ficha);
		
		salvarFicha(ficha);
		
	}
	
	public void remover(FichaAvaliacaoDestaque ficha) throws DAOException {
		
		ficha.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaque.class, "fichaDestaque.id", ficha.getId()));
		ficha.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "fichaDestaque.id", ficha.getId()));
    	for (QuesitoFichaDestaque q : ficha.getQuesitos()) {
    		q.setItens(getGenericDao().findByField(ItemFichaDestaque.class, "quesito.id", q.getId()));
    		q.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "quesitoDestaque.id", q.getId()));
    	}
		
    	if (ValidatorUtil.isNotEmpty(ficha.getPareceres()))
    		remove(ficha.getPareceres());
		
		for (QuesitoFichaDestaque quesito : ficha.getQuesitos()) {
			
			if (ValidatorUtil.isNotEmpty(quesito.getPareceres()))
				remove(quesito.getPareceres());
			
			if (ValidatorUtil.isNotEmpty(quesito.getItens()))
				remove(quesito.getItens());
		}
		
		if (ValidatorUtil.isNotEmpty(ficha.getQuesitos()))
			remove(ficha.getQuesitos());

		remove(ficha);		
	}
	
	public void ativarInativar(FichaAvaliacaoDestaque ficha) throws DAOException, NegocioException {
		
		validaAtivarInativar(ficha);
		
		getGenericDao().updateField(FichaAvaliacaoDestaque.class, ficha.getId(), "ativo", !ficha.isAtivo());
		
	}
	
	private void salvarFicha(FichaAvaliacaoDestaque ficha) throws DAOException {
		saveOrUpdate(ficha);
		
		for (QuesitoFichaDestaque quesito : ficha.getQuesitos()) {
			boolean isQuesitoIdZero = quesito.getId() == 0;
			saveOrUpdate(quesito);
			for (ParecerFichaDestaque parecer : quesito.getPareceres()) {
				if (isQuesitoIdZero)
					parecer.setId(0);
				saveOrUpdate(parecer);
			}
				
			for (ItemFichaDestaque item : quesito.getItens()) {
				if (isQuesitoIdZero)
					item.setId(0);
				saveOrUpdate(item);
			}
		}		
		
		for (ParecerFichaDestaque parecer : ficha.getPareceres()) {
			saveOrUpdate(parecer);
		}
	}
	
	private void salvarDocumento(FichaAvaliacaoDestaque ficha) throws DAOException {
		if (ficha.getArquivo() != null && ficha.getArquivo().getId() == 0) {
			long idArquivo = service.inserirArquivo(	ficha.getArquivo(), 
														getUsuarioLogado().getPessoaFisica().getId(), 
														getUsuarioLogado().getPessoaFisica().getNmPessoa(), 
														TipoDocumento.ANEXO);
			ficha.setIdDocumento(idArquivo);
		}
	}
	
	private void removerItensPareceresQuesitos(FichaAvaliacaoDestaque ficha, FichaAvaliacaoDestaque fichaBanco) throws DAOException {
		
		for (QuesitoFichaDestaque quesitoBanco : fichaBanco.getQuesitos()) {
			boolean quesitoContinua = false;
			
			for (QuesitoFichaDestaque quesito : ficha.getQuesitos()) {
				if (quesitoBanco.getId() == quesito.getId()) {
										
					if (quesitoBanco.getOrdem() == quesito.getOrdem()) 
						quesitoContinua = true;
					else
						quesito.setId(0);
					
					// se o quesito continua, verifica se os itens e pareceres dele continuam
					for (ItemFichaDestaque itemBanco : quesitoBanco.getItens()) {
						boolean itemContinua = false;
						
						for (ItemFichaDestaque item : quesito.getItens()) {
							if (itemBanco.getId() == item.getId()) {
								item.setQuesito(quesito);
								if (item.getOrdem() == itemBanco.getOrdem())
									itemContinua = true;
								else {
									item.setId(0);
									item.setQuesito(quesito);
								}
								
								break;
							}
						}
						
						if (!itemContinua)
							remove(itemBanco);
					}
					
					for (ParecerFichaDestaque parecerBanco : quesitoBanco.getPareceres()) {
						boolean parecerContinua = false;
						
						for (ParecerFichaDestaque parecer : quesito.getPareceres()) {
							if (parecerBanco.getId() == parecer.getId()) {
								if (parecerBanco.getOrdem() == parecer.getOrdem())
									parecerContinua = true;
								else {
									parecer.setId(0);
									parecer.setQuesitoDestaque(quesito);
								}
							}
						}
						
						if (!parecerContinua)
							remove(parecerBanco);
					}
					
				}
			}
			
			if (!quesitoContinua) {
				for (ParecerFichaDestaque parecer : quesitoBanco.getPareceres()) {
					remove(parecer);
				}
				for (ItemFichaDestaque item : quesitoBanco.getItens())
					remove(item);
				remove(quesitoBanco);
			}
		}
		
		for (ParecerFichaDestaque parecerBanco : fichaBanco.getPareceres()) {
			boolean parecerContinua = false;
			
			for (ParecerFichaDestaque parecer : ficha.getPareceres()){
				if (parecerBanco.getId() == parecer.getId()) {
					if (parecerBanco.getOrdem() == parecer.getOrdem())
						parecerContinua = true;
					else {
						parecer.setId(0);
						break;
					}
				}
			}
			
			if (!parecerContinua)
				remove(parecerBanco);
		}
		
	}
	
	private void validaAtivarInativar(FichaAvaliacaoDestaque ficha) throws NegocioException, DAOException {
		if(!ficha.isAtivo() && getGenericDao().countByFields(	FichaAvaliacaoDestaque.class, 
											new String[]{ "evento.id", "ativo"}, 
											new Object[]{ ficha.getEvento().getId(), true}) > 0)
			throw new NegocioException("Já existe uma ficha de avaliação de destaque ativa para o evento.");		
	}

	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioFicha(FichaDestaquePreenchidaDto obj, boolean publico, String usuarioRequisicao, Boolean isCoordenadorArea) throws Exception {

		SucupiraTempFile entrada = new RelatorioFichaClassificacaoDestaque().gerar(obj, null,"", usuarioRequisicao, new String[]{"<PRODUÇÃO INTELECTUAL><TRABALHO DE CONCLUSÃO><EGRESSO>"});
		SucupiraTempFile saida = SucupiraPdfReportIText.adicionaMarcaDagua(entrada, usuarioRequisicao, false);

		return new AsyncResult<SucupiraTempFile>(saida);

	}


}
