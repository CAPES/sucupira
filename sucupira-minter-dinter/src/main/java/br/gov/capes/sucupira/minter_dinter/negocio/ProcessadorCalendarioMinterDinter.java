package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioModalidadeProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dominio.CalendarioMinterDinter;

@Stateless
public class ProcessadorCalendarioMinterDinter extends ProcessadorCadastro {
	
	/**
	 * Verifica e validas as regras de negócio de um calendário minter/dinter
	 * 
	 * @param calendario
	 * @throws NegocioException
	 */
	public void validarSalvar(CalendarioMinterDinter calendario) throws NegocioException{
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		List<CalendarioEvento> calendariosBanco = getDao(CalendarioEventoDao.class).findCalendarioComModalidades(calendario.getEvento().getId(), calendario.getDataInicial(), calendario.getDataFinal(), null);
		for(CalendarioEvento calendarioBanco : calendariosBanco){
			if (calendarioBanco.getId() != calendario.getId()){
				lista.addErro("Já existe um calendário para o evento informado com datas de início e fim concomitantes.");
				break;
			}
		}
		
		if(calendario.getId() > 0){
			CalendarioMinterDinter cal = getGenericDao().findByPrimaryKey(calendario);
			getGenericDao().detach(cal);
			if (cal.getEvento().getId() != calendario.getEvento().getId() && getDao(CalendarioEventoDao.class).getQtdProjetosMinterDinterByCalendario(calendario.getId()) > 0){
				lista.addErro("O evento do calendário não pode ser alterado, pois existe(m) projetos(s) de minter e/ou dinter submetidos nele.");
			}
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	/**
	 * Cadastra ou atualiza um calendário minter/dinter
	 * @param calendario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void salvar(CalendarioMinterDinter calendario) throws NegocioException, DAOException {
		
		validarSalvar(calendario);

		setarHoraCalendario(calendario);
		
		save(calendario);
		
		salvarCalendarioModalidade(calendario);
		
	}

	/**
	 * Cadastra ou atualiza as modalidades do calendário minter/dinter
	 * @param calendario
	 * @throws DAOException
	 */
	private void salvarCalendarioModalidade(CalendarioMinterDinter calendario) throws DAOException {
		
		boolean salvarNovoCalendarioModalidade = true;
		
		List<CalendarioModalidadePrograma> calendariosModalidate = getDao(CalendarioModalidadeProgramaDao.class).findByCalendario(calendario.getId());
		for(CalendarioModalidadePrograma cmp : calendariosModalidate){
			if(
				(calendario.getEvento().isPropostaMinterDinterAcademico() && cmp.getModalidade().isProfissional())
				|| 
				(calendario.getEvento().isPropostaMinterDinterProfissional() && cmp.getModalidade().isAcademica())	
			){
				remove(cmp);
			}else{
				salvarNovoCalendarioModalidade = false;
			}
		}
		
		if(salvarNovoCalendarioModalidade){
			
			CalendarioModalidadePrograma calModalidade = new CalendarioModalidadePrograma();
			calModalidade.setCalendario(new CalendarioEvento());
			calModalidade.getCalendario().setId(calendario.getId());
			
			if (calendario.getEvento().isPropostaMinterDinterAcademico()){
				calModalidade.setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
			}else if (calendario.getEvento().isPropostaMinterDinterProfissional()){
				calModalidade.setModalidade(new ProgramaModalidade(ProgramaModalidade.PROFISSIONAL));
			}
			
			save(calModalidade);
			
		}
	}
	
	/**
	 * Remove um calendário minter, desde que não tenha dependências
	 * @param calendario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(CalendarioMinterDinter calendario) throws NegocioException, DAOException {
		validarRemocao(calendario);
		
		List<CalendarioModalidadePrograma> calendariosMod = getDao(CalendarioModalidadeProgramaDao.class).findByCalendario(calendario.getId());
		for (CalendarioModalidadePrograma cmp : calendariosMod){
			remove(cmp);
		}
		
		remove(calendario);
	}

	/**
	 * Método responsável no ajuste da hora no calendário
	 * 
	 * @param calendario
	 */
	private void setarHoraCalendario(CalendarioMinterDinter calendario){
		
		if(ValidatorUtil.isNotEmpty(calendario.getHoraInicial()) && ValidatorUtil.isNotEmpty(calendario.getHoraFinal())){
				
			String horaMinutosInicio = CalendarUtil.getHoraMinutosSegundos(calendario.getHoraInicial());
			String horaMinutosFinal = CalendarUtil.getHoraMinutosSegundos(calendario.getHoraFinal());
				
			calendario.setDataInicial(CalendarUtil.setHoraMinutosSegundos(calendario.getDataInicial(), horaMinutosInicio));
			calendario.setDataFinal(CalendarUtil.setHoraMinutosSegundos(calendario.getDataFinal(), horaMinutosFinal));
				
		}
		else{
			calendario.setDataInicial(CalendarUtil.setHoraMinutosSegundos(calendario.getDataInicial(), "00:00:00"));
			calendario.setDataFinal(CalendarUtil.setHoraMinutosSegundos(calendario.getDataFinal(), "23:59:59"));
		}
	}
	
	/**
	 * Verifica a possibilidade de exclusão do calendario
	 * 
	 * @param calendario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void validarRemocao(CalendarioMinterDinter calendario) throws NegocioException, DAOException{
		if (getDao(CalendarioEventoDao.class).getQtdProjetosMinterDinterByCalendario(calendario.getId()) > 0){
			throw new NegocioException("O calendário não pode ser removido, pois existe(m) projetos(s) de minter e/ou dinter submetidos nele.");
		}
	}

	/**
	 * Valida a desativação ou ativação de um calendário minter/dinter
	 * @param calendario
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validateAtivarDesativar(CalendarioMinterDinter calendario) throws DAOException, NegocioException {
		if(calendario.getDataExclusao() == null) {
			//Se está null então será uma desativação e tem que ver se já não tem projetos associados
			if(getDao(CalendarioEventoDao.class).getQtdProjetosMinterDinterByCalendario(calendario.getId()) > 0){
				throw new NegocioException("O calendário não pode ser desativado, pois existe(m) projetos(s) de minter e/ou dinter submetidos nele.");
			}
		}else{
			//Deve verificar se já não tem alguém concomitante
			if(getDao(CalendarioEventoDao.class).existeCalendario(calendario.getDataInicial(), calendario.getDataFinal(), calendario.getEvento().getId(), calendario.getId(), 0)){
				throw new NegocioException("Não é possível ativar este calendário, pois já existe um outro calendário ativo para o mesmo ano base e dentro do período deste.");
			}
		}
	}
	
	/**
	 * Ativa ou desativa um calendário minter/dinter
	 * @param calendario
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void ativarDesativar(CalendarioMinterDinter calendario) throws DAOException, NegocioException {
		
		validateAtivarDesativar(calendario);
		
		if(calendario.getDataExclusao() != null){
			calendario.setDataExclusao(null);
		}else{
			calendario.setDataExclusao(new Date());
		}
		update(calendario);
		
	}

}
