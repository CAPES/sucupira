package br.gov.capes.sucupira.coletaonline.integracaodiscentelegado;

import java.util.Date;
import java.util.GregorianCalendar;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import com.google.common.base.Throwables;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.negocio.RelacionamentoPessoaHelper;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.discentelegado.dao.DiscenteLegadoDao;
import br.gov.capes.discentelegado.dao.DiscenteLegadoPersistDao;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.scpb.webservice.MotivoEnum;
import br.gov.capes.scpb.webservice.ParamCancelamentoBolsaDiscente;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.webservice.scpb.ScpbBolsaService;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por sincronizar o discente no sucupira com o discente
 * no legado
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ServicoDiscenteLegado extends ProcessadorSucupira {

	/** Responsável pelas consultas do discente legado no banco Postgres */
	@Inject
	private DiscenteLegadoPersistDao discenteLegadoPersistDao;

	@Inject
	private DiscenteLegadoDao discenteLegadoDao;

	/** Responsável pelo gerenciamento de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;

	/** Responsável pelas opeções do relacionamento pessoa */
	@Inject
	private RelacionamentoPessoaHelper relacionamentoHelper;

	@Inject
	private ScpbBolsaService service;

	/**
	 * Verifica se o sac está fechado e lança excessão caso esteja fechado
	 * 
	 * @param cpf
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public boolean checkSacFechado(Discente discente) throws NegocioException {
		if (service.isSacFechado(discente.getId()))
				throw new NegocioException("Não é possível alterar o discente bolsista, pois o SAC (Sistema de "
						+ "Acompanhamento de Concessões) encontra-se fechado.");

		return false;
	}
	
	/**
	 * Método que verifica se o SAC encontra-se fechado para o discente passado como parâmetro.
	 * Caso o discente em questão não esteja cadastrado, retorna false.
	 * @param discente
	 * @return
	 * @throws NegocioException 
	 */
	public boolean isSacFechado(Discente discente) throws NegocioException{
		
		if (discente == null)
			return false;
		if (discente.getId()==0)
			return false;
		
		return service.isSacFechado(discente.getId());

	}

	/**
	 * Responsável por sincronizar a base do Sucupira com o discente legado
	 * 
	 * @param discente
	 * @param programaEmRede
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void sincronizar(Discente discente, boolean cancelarBolsa) throws DAOException, NegocioException {

		if (ParametroHelper.getInstance().getParametroLong("sucupira.integracaodiscentelegado") == 1) {

			setTimeDsDh(discente);

			if (discente.getGrauAcademico().isGraduacao()) {
//				desativarDiscenteLegado(discente);

				/*
				 * Retiro a referência do discenteLegado no sucupira caso seja
				 * de graduação
				 */
//				if (!isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//					discente.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(null);
//					update(discente.getAssociacaoIesDiscenteAtual());
//				}

				return;
			}

//			DiscenteLegado legado = ParserDiscenteLegado.parse(discente,
//					getDao(ProgramaDao.class).isProgramaEmAssociacao(discente.getPrograma().getId()));

//			discenteLegadoPersistDao.saveUpdateDiscenteLegado(legado);

//			 Atualiza ID do discenteLegado no sucupira 
//			if (isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//				discente.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(legado.getId());
//				update(discente.getAssociacaoIesDiscenteAtual());
//			}

			/*
			 * Se a situação no legado estiver igual a do sucupira, então é
			 * aproveitado o ID
			 */
//			DiscenteSituacaoLegado situacaoAtual = discenteLegadoDao.findSituacaoAtualByDiscente(legado.getId());
//			if (!isEmpty(situacaoAtual) && situacaoAtual.getSituacao() == legado.getSituacao().getSituacao())
//				legado.getSituacao().setId(situacaoAtual.getId());
//
//			legado.getSituacao().setIdDiscente(legado.getId());
//			discenteLegadoPersistDao.saveSituacaoLegado(legado.getSituacao()); 

			/*
			 * Caso seja uma situação de saída, então a bolsa deverá ser
			 * cancelada
			 */
			if (discente.getSituacaoAtual().isSaida() && cancelarBolsa)
				cancelarBolsa(discente, null);

		}
	}
	
	public void sincronizarMudancaIes(Discente discente) throws DAOException, NegocioException {

		if (ParametroHelper.getInstance().getParametroLong("sucupira.integracaodiscentelegado") == 1) {

			setTimeDsDh(discente);

			if (discente.getGrauAcademico().isGraduacao()) {
//				desativarDiscenteLegado(discente);

				/*
				 * Retiro a referência do discenteLegado no sucupira caso seja
				 * de graduação
				 */
//				if (!isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//					discente.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(null);
//					update(discente.getAssociacaoIesDiscenteAtual());
//				}

				return;
			}

//			DiscenteLegado legado = ParserDiscenteLegado.parse(discente,
//					getDao(ProgramaDao.class).isProgramaEmAssociacao(discente.getPrograma().getId()));
//
//			discenteLegadoPersistDao.saveUpdateDiscenteLegado(legado);

			//Atualiza ID do discenteLegado no sucupira 
//			if (isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//				discente.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(legado.getId());
//				update(discente.getAssociacaoIesDiscenteAtual());
//			}

			/*
			 Coloca a situação que está sendo transferida do discente legado, para cancelado. 
			 */
//			legado.setSituacao(new DiscenteSituacaoLegado());
//			legado.getSituacao().setSituacao(DiscenteSituacaoLegado.CANCELADO);
//			legado.getSituacao().setDataSituacao(discente.getAssociacaoIesDiscenteAtual().getDhFim());
//			legado.getSituacao().setDhUltimaAlteracao(new Date());
//			legado.getSituacao().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
//			legado.getSituacao().setIdDiscente(legado.getId());
//			
//			discenteLegadoPersistDao.saveSituacaoLegado(legado.getSituacao());

			/*
			 * Caso seja uma situação de saída, então a bolsa deverá ser
			 * cancelada
			 */
			cancelarBolsa(discente, MotivoEnum.TRANSFERIDO_IES.name());

		}
	}

	public void sincronizarMigracao(Discente discente, boolean cancelarBolsa) throws DAOException, NegocioException {

		if (ParametroHelper.getInstance().getParametroLong("sucupira.integracaodiscentelegado") == 1) {

			setTimeDsDh(discente);

			if (discente.getGrauAcademico().isGraduacao()) {
//				desativarDiscenteLegado(discente);

				/*
				 * Retiro a referência do discenteLegado no sucupira caso seja
				 * de graduação
				 */
//				if (!isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//					discente.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(null);
//					update(discente.getAssociacaoIesDiscenteAtual());
//				}

				return;
			}

//			DiscenteLegado legado = ParserDiscenteLegado.parse(discente,
//					getDao(ProgramaDao.class).isProgramaEmAssociacao(discente.getPrograma().getId()));
//			
//			/*
//			 Coloca a situação que está sendo transferida do discente legado, para cancelado. 
//			 */
//			legado.setSituacao(new DiscenteSituacaoLegado());
//			legado.getSituacao().setSituacao(DiscenteSituacaoLegado.DESLIGADO);
//			legado.getSituacao().setDataSituacao(discente.getSituacaoAtual().getData());
//			legado.getSituacao().setDhUltimaAlteracao(new Date());
//			legado.getSituacao().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
//			legado.getSituacao().setIdDiscente(legado.getId());
//			
//			discenteLegadoPersistDao.saveSituacaoLegado(legado.getSituacao());

			/*
			 * Caso seja uma situação de saída, então a bolsa deverá ser
			 * cancelada
			 */
			if(cancelarBolsa)
				cancelarBolsa(discente, MotivoEnum.TRANSFERIDO_PPG.name());

		}
	}
	
	/**
	 * Atualiza as datas de ultima alteração e os usuários que realizaram as
	 * ultima alteração
	 * 
	 * @param discente
	 */
	private void setTimeDsDh(Discente discente) {
		discente.getSituacaoAtual()
				.setData(CloneUtil.clone(CalendarUtil.setHoraMinutos(discente.getSituacaoAtual().getData())));

		discente.setDhUltimaAlteracao(new Date());
		discente.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

		discente.getSituacaoAtual().setDhUltimaAlteracao(new Date());
		discente.getSituacaoAtual().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
	}

	/**
	 * Responsável por desativar a bolsa de um discente, caso ele possua uma
	 * 
	 * @param discente
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cancelarBolsa(Discente discente, String motivo) throws NegocioException {
		ParamCancelamentoBolsaDiscente params = new ParamCancelamentoBolsaDiscente();


		String motivoAtual = (motivo!= null ? motivo:getMotivo(discente.getSituacaoAtual().getDiscenteSituacao()));
		
		params.setIdDiscente(discente.getId());
		params.setMotivo(motivoAtual);
		params.setObservacao(getObservacao(motivoAtual));
		params.setUsuarioProcessamento(getUsuarioLogado().getLogin());

		GregorianCalendar calendar = new GregorianCalendar();
		
		calendar.setTime(motivoAtual.equals(MotivoEnum.TRANSFERIDO_IES.name())?discente.getAssociacaoIesDiscenteAtual().getDhFim():discente.getSituacaoAtual().getData());
		
		try {
			XMLGregorianCalendar dataCancelamento = DatatypeFactory.newInstance().newXMLGregorianCalendar(calendar);
			params.setDataCancelamento(dataCancelamento);
		} catch (DatatypeConfigurationException e) {
			Throwables.propagate(e);
		}

		service.cancelarBolsaDiscente(params);
	}

	/**
	 * Retorna uma observação para o cancelamento da bolsa, baseado na situacao
	 * do mesmo
	 * 
	 * @param situacao
	 * @return
	 */
	private static String getObservacao(String motivo) {
		String retorno = "Bolsa Cancelada pelo Sistema Sucupira, devido ";

		if(motivo.equals(MotivoEnum.TRANSFERIDO_IES.name()))
			return retorno += " à trasferência de Instituição de Ensino do discente.";
		
		if(motivo.equals(MotivoEnum.TRANSFERIDO_PPG.name()))
			return retorno += " migração do discente para um novo programa.";
		
		if (motivo.equals(MotivoEnum.ABANDONADO.name()))
			retorno += "ao cancelamento";
		else if (motivo.equals(MotivoEnum.DESLIGADO.name()))
			retorno += "ao desligamento";
		else if (motivo.equals(MotivoEnum.TITULADO.name()))
			retorno += "à titulação";
		else if(motivo.equals(MotivoEnum.MUDANCA_NIVEL.name()))
			retorno += "à mudança de nível";

		retorno += " do discente";

		return retorno;
	}

	/**
	 * Retorna um motivo de cancelamento da bolsa baseado na situação do
	 * discente
	 * 
	 * @param situacao
	 * @return
	 */
	public static String getMotivo(DiscenteSituacao situacao) {
		if (situacao.isMudancaComDefesa() || situacao.isMudancaSemDefesa())
			return MotivoEnum.MUDANCA_NIVEL.name();
		else if (situacao.isAbandonado())
			return MotivoEnum.ABANDONADO.name();
		else if (situacao.isDesligado())
			return MotivoEnum.DESLIGADO.name();
		else if (situacao.isTitulado())
			return MotivoEnum.TITULADO.name();

		return null;
	}

	/**
	 * Responsável por desativar um discente no banco legado
	 * 
	 * @param discente
	 * @throws DAOException
	 * @throws NegocioException
	 */
//	public void desativarDiscenteLegado(Discente discente) throws DAOException, NegocioException {
//		if (!isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//
//			DiscenteSituacaoLegado situacaoAtual = discenteLegadoDao
//					.findSituacaoAtualByDiscente(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado());
//			if (situacaoAtual == null || !situacaoAtual.isCancelado()) {
//
//				DiscenteSituacaoLegado situacao = new DiscenteSituacaoLegado();
//
//				situacao.setIdDiscente(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado());
//				situacao.setSituacao(DiscenteSituacaoLegado.CANCELADO);
//				situacao.setDataSituacao(new Date());
//				situacao.setDsUsuarioUltimaAlteracao(discente.getDsUsuarioUltimaAlteracao());
//				situacao.setDhUltimaAlteracao(discente.getDhUltimaAlteracao());
//
//				discenteLegadoPersistDao.saveSituacaoLegado(situacao);
//			}
//		}
//	}

	/**
	 * Responsável por associar as bolsas ao discente
	 * 
	 * @param discente
	 * @param bolsas
	 * @throws DAOException
	 */
	public void associarBolsa(Discente discente, PessoaBolsaLegado b) throws DAOException {

		Date hoje = new Date();

		if (b.getId() == 0)
			b.setDataSituacao(hoje);

		b.setIdBeneficiado(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado());
		b.setInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino());
		b.setPrograma(discente.getPrograma().getId());
		b.setIdNivelBolsa(PessoaBolsaLegado.getIdNivelBolsaByNivelAcademico(discente.getGrauAcademico().getId()));

		if (b.isCancelada())
			b.setDataSituacao(b.getFimBolsa());

		b.setDataUltAlteracao(hoje);
		b.setUsuarioUltAlteracao(getUsuarioLogado().getLogin());

		if (b.getRelacionamento().getId() == 0) {
			b.setRelacionamento(relacionamentoHelper.obterRelacionamento(
					b.getRelacionamento().getSuperPapel().getPessoa(), TipoPapelPessoa.TIPO_AGENCIA_FOMENTO,
					discente.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_VINCULO_TRABALHO,
					TipoRelacionamentoPessoa.TIPO_BOLSA, getUsuarioLogado()));
		} else {

			PapelPessoa papelFinanciador = b.getRelacionamento().getSuperPapel();

			b.setRelacionamento(
					getDao(RelacionamentoPessoaDao.class).findByRelacinamentoPessoa(b.getRelacionamento().getId()));
			b.getRelacionamento().setSuperPapel(papelFinanciador);
			b.getRelacionamento().setDhUltimaAlteracao(hoje);
			b.getRelacionamento().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

			servicoPessoa.ativarRelacionamento(b.getRelacionamento());
		}

//		discenteLegadoPersistDao.saveUpdateBolsa(b);

	}

	/**
	 * Responsável por atualizar a data de matricula de um discente no legado
	 * 
	 * @param matricula
	 * @throws DAOException
	 */
//	public void atualizarDataMatricula(DiscenteSituacaoCurso matricula) throws DAOException {
//
//		if (ParametroHelper.getInstance().getParametroLong("sucupira.integracaodiscentelegado") == 1) {
//			if (!isEmpty(matricula.getDiscente().getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//
//				DiscenteLegado legado = new DiscenteLegado();
//
//				legado.setId(matricula.getDiscente().getAssociacaoIesDiscenteAtual().getIdDiscenteLegado());
//				legado.setDataMatricula(matricula.getData());
//				legado.setDhUltimaAlteracao(new Date());
//				legado.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
//
//				discenteLegadoPersistDao.updateMatricula(legado);
//			}
//		}
//	}

	/**
	 * Responsável por remover uma bolsa
	 * 
	 * @param idBolsa
	 * @throws DAOException
	 */
//	@AcessoPermitido
//	public void removerBolsa(long idBolsa) throws DAOException {
//		discenteLegadoPersistDao.removerSituacoesBolsa(idBolsa);
//		discenteLegadoPersistDao.removerBolsa(idBolsa);
//	}
	
	/**
	 * Responsável por remover uma situação
	 * 
	 * @param idBolsa
	 * @throws DAOException
	 */
//	@AcessoPermitido
//	public void removerSituacoes(List<Long> ids) throws DAOException {
//		for(Long id : ids) {
//			discenteLegadoPersistDao.removerSituacao(id);			
//		}
//	}
}
