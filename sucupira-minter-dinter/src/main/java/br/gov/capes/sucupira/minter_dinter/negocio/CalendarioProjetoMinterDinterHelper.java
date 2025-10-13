package br.gov.capes.sucupira.minter_dinter.negocio;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.AbstractSucupiraHelper;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.sucupira.minter_dinter.dao.CalendarioMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.CalendarioMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.jsf.ConsultadorPropostaMinterDinterMBean;

/**
 * Classe helper criada para centralizar validações e operações relativas ao calendário de projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@RequestScoped
public class CalendarioProjetoMinterDinterHelper extends AbstractSucupiraHelper{
	
	/**
	 * Método que verifica se a proposta passada como parâmetro existe e é vigente na data atual, 
	 * caso não seja retorna uma ListaMensagemNegocio com as mensagens de erro
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException
	 */
	
	@EJB
	private ProcessadorPropostaMinterDinter processadorProposta;
	private List<PropostaSituacaoMinterDinter> diligenciasSituacao;
	
	public ListaMensagemNegocio validaPeriodoCalendarioSubmissaoProjeto(PropostaMinterDinter projeto, String mensagemPersonalizada) throws DAOException{
		
	     
		int diasRespostaDiligencia = processadorProposta.getParametroInt(FacadeFabricaDominio.getFabricaAvaliacao().newParametrosGeraisAvaliacao().NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_MINTER_DINTER);
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		PropostaSituacaoMinterDinter situacaoAtual = getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(projeto.getId());
		
		if (situacaoAtual.getTipo().isEnviada()) {
			Date dataCadastroDiligencia = getDao(PropostaSituacaoMinterDinterDao.class)
					.recuperaDhUltimaSituacao(projeto.getId(), TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA);
			if (dataCadastroDiligencia != null) {
				boolean retorno = verificarPrazoDiligencia(dataCadastroDiligencia,  diasRespostaDiligencia);
				if (retorno) {
					erros.addErro("Prazo de diligência técnica expirado.");
				} 
			}
		}
		
		if (situacaoAtual.getTipo().isEmDiligenciaTecnica() || situacaoAtual.getTipo().isPrazoRespostaDiligenciaTecnicaExpirado())
			return erros;
		
		CalendarioMinterDinter calendarioProjeto = getDao(CalendarioMinterDinterDao.class).findCalendarioByProjeto(projeto.getId());
		ConsultadorPropostaMinterDinterMBean consultador = new ConsultadorPropostaMinterDinterMBean();
		String resposta = 	consultador.projetoEmDiligenciaTecnica(projeto);
		
		if(ValidatorUtil.isEmpty(calendarioProjeto)){
			erros.addErro("Não existe um calendário de projeto vigente.");
		}else if(!CalendarUtil.isContidoPeriodo(new Date(), calendarioProjeto.getDataInicial(), calendarioProjeto.getDataFinal()) && resposta.equals("NÃO")){
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			Date dataLimite = null;
			try {
				dataLimite = sdf.parse(ParametroHelper.getInstance().
						getParametro(ParametrosGerais.DATA_LIMITE_SUBMISSAO_PROJETO_MINTER_DINTER)+":59");
				
			} catch (ParseException e) {
				dataLimite = null;
			}
			
			if(dataLimite != null){
				if(dataLimite.before(new Date())){
					erros.addErro(mensagemPersonalizada);
				}
			}else{
				erros.addErro(mensagemPersonalizada);
			}
		}
		return erros;
	}

	/**
	 * Metodo criado para validar se existe calendário ativo para projetos minter/dinter, independente da situação.
	 * 
	 * */
	public ListaMensagemNegocio validaPeriodoCalendarioRetornoDeProjeto(PropostaMinterDinter projeto, String mensagemPersonalizada) throws DAOException{
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		CalendarioMinterDinter calendarioProjeto = getDao(CalendarioMinterDinterDao.class).findCalendarioByProjeto(projeto.getId());
		if(ValidatorUtil.isEmpty(calendarioProjeto)){
			erros.addErro("Não existe um calendário de projeto vigente.");
		}else if(!CalendarUtil.isContidoPeriodo(new Date(), calendarioProjeto.getDataInicial(), calendarioProjeto.getDataFinal())){
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			
			Date dataLimite = null;
			try {
				dataLimite = sdf.parse(ParametroHelper.getInstance().
						getParametro(ParametrosGerais.DATA_LIMITE_SUBMISSAO_PROJETO_MINTER_DINTER)+":59");
				
			} catch (ParseException e) {
				dataLimite = null;
			}
			
			if(dataLimite != null){
				if(dataLimite.before(new Date())){
					erros.addErro(mensagemPersonalizada);
				}
			}else{
				erros.addErro(mensagemPersonalizada);
			}
		}
		return erros;
	}
	
	
	public static boolean verificarPrazoDiligencia(Date dataCadastroDiligencia, int diasRespostaDiligencia) {
        try {
            // Adicionando os dias à data recebida
        	long diasEmMilissegundos = diasRespostaDiligencia * 24L * 60 * 60 * 1000;

            Date dataFimResposta = new Date(dataCadastroDiligencia.getTime() + diasEmMilissegundos);
            
            // Obtendo a data atual
            Date dataAtual = new Date(); 
            
            // Retorna verdadeiro se a dataFimResposta  for maior ou igual à data atual
           return dataAtual.after(dataFimResposta) ; 
                	
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
	
	
	
}
