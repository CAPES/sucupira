package br.gov.capes.sucupirabase.seguranca.acesso;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoRelacionamentoDao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoSituacaoSubDiligenciaAdapter;
import br.gov.capes.comum.ppg_classificacao.dao.ConsultaAgendaConsultorDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IClientelaQualisDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.Consultor;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;


/**
 * Responsável pela verificação do acesso ao portal do consultor.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ApplicationScoped
public class AcessoPortalConsultor extends AcessoMenuExecutor {
	
	@Override
	public void processar(DadosAcesso dados) throws ArqException{
		UsuarioSucupira usuario = dados.getUsuario();
		
		IContextoRelacionamentoDao contextoDao = FacadeFabricaDao.getFabricaAvaliacao().getContextoRelacionamentoDao();
		IClientelaQualisDao clientelaQualisDao = FacadeFabricaDao.getFabricaQualis().getClientelaQualisDao();
		
		List<EventoSAE> eventosSAE = getDao(ConsultasSAEDao.class).findEventosByPessoa(usuario.getPessoaFisica().getId(),false);
		List<AreaAvaliacao> areasSAE = getDao(ConsultasSAEDao.class).findAreaByIdPessoaConsultor(usuario.getId(), false);
		List<Long> ids = SucupiraUtil.getIdsObjetos(eventosSAE, "id");
		List<Long> idsAreas = SucupiraUtil.getIdsObjetos(areasSAE, "id");
		
		boolean existePropostaPermissao = FacadeFabricaDao.getFabricaPcn().getAcessoPropostasCoordAreaDao().existemPropostaPermitida(idsAreas, 
												FacadeFabricaDominio.getFabricaPcn().newAcessoPropostasCoordArea().ACESSO_COMISSAO(), ids);
		
		boolean existePropostaMinterDinterPermissao = FacadeFabricaDao.getFabricaMinterDinter().getAcessoPropostasMinterDinterCoordAreaDao().
					existemPropostaMinterDinterPermitida(idsAreas, FacadeFabricaDominio.getFabricaPcn().newAcessoPropostasCoordArea().ACESSO_COMISSAO(), ids);
		
		boolean possuiPermissaoQualis = clientelaQualisDao.possuiAcessoVeiculoPublicacao(usuario.getPessoaFisica().getId());
		
		boolean possuiPermissaoIndicadores = getDao(ConsultasSAEDao.class).findPermissaoIndicadores(usuario.getPessoaFisica().getId(), ModalidadeSAE.SEMINARIO_PREPARACAO);
	
		boolean possuiAgendaAvaliacao = getDao(ConsultaAgendaConsultorDao.class).isAcompanhaFichaAvaliacao(usuario.getPessoaFisica().getId());
		
		boolean possuiAgendaDestaque = getDao(ConsultaAgendaConsultorDao.class).isAcompanhaFichaAvaliacaoDestaque(usuario.getPessoaFisica().getId());

		if(contextoDao.isConsultor(usuario.getPessoaFisica().getId(),null,null) || possuiAgendaAvaliacao || existePropostaPermissao || existePropostaMinterDinterPermissao || possuiPermissaoQualis || possuiPermissaoIndicadores || possuiAgendaDestaque){
			RelacionamentoPessoa rp = contextoDao.findConsultor(usuario.getPessoaFisica().getId());
			
			if(ValidatorUtil.isEmpty(rp))
				if (getDao(ConsultasSAEDao.class).existeConsultorByPessoaAndIdEvento(usuario.getPessoaFisica().getId(), ids))
					rp = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoaTipoSubPapelTipoSuperPapelTipoRelacionamento(usuario.getPessoaFisica().getId(),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
			
			if(ValidatorUtil.isNotEmpty(rp)){
				//Áreas da avaliação do APCN
				List<AreaAvaliacao> areas = contextoDao.findAreasConsultor(rp.getId());
				
				if (isMembroComissaoVisita(eventosSAE)){
					for(EventoSAE e : eventosSAE){
						AreaAvaliacao a = new AreaAvaliacao(e.getIdArea(), e.getNomeArea());
						if(!areas.contains(a))
							areas.add(a);
					}
				}
				
				List<AreaAvaliacao> areasMinter = null;
				
				//Áreas de avaliação do minter/dinter
				if(!ValidatorUtil.isEmpty(eventosSAE))
					areasMinter = FacadeFabricaDao.getFabricaAvaliacao().getContextoAvaliacaoDao().findAreasContextoEvento(
							SucupiraUtil.getIdsObjetos(eventosSAE, "id"), FacadeFabricaDominio.getFabricaAvaliacao().newTipoAvaliacao().isAvaliacaoMinterDinter());
				
				if(ValidatorUtil.isNotEmpty(areasMinter)){
					if(ValidatorUtil.isEmpty(areas))
						areas = new ArrayList<AreaAvaliacao>();
					
					for(AreaAvaliacao a : areasMinter)
						if(!areas.contains(a))
							areas.add(a);
				}
				
				if (ValidatorUtil.isNotEmpty(areasSAE)){
					if(ValidatorUtil.isEmpty(areas))
						areas = new ArrayList<AreaAvaliacao>();
					
					for(AreaAvaliacao a : areasSAE)
						if(!areas.contains(a))
							areas.add(a);
				}
				
				Consultor cons = new Consultor(rp);
				cons.setAreasAvaliacao(areas);
				cons.setEventosSAE(SucupiraUtil.getIdsObjetos(eventosSAE, "id"));
				usuario.setConsultor(cons);
				
				dados.setConsultor(true);
				
				if(existePropostaPermissao)
					dados.setConsultorAvaliacao(true);
				
				if(existePropostaMinterDinterPermissao)
					dados.setConsultorMinterDinter(true);
				
				if(possuiPermissaoQualis){
					dados.setConsultorQualis(true);
					cons.setAreasQualis(clientelaQualisDao.findAreasPossuiAcessoVeiculoPublicacao(rp.getId()));
				}
				
				usuario.addGrupo(getConfiguracaoGrupo(Grupo.CONSULTOR_AREA));
				usuario.addAcessoModulo(Modulo.PORTAL_CONSULTOR);
			}
		} else {
			
			List<EventoSAE> eventosSAEMembroVisita = getDao(ConsultasSAEDao.class).findEventosByPessoa(usuario.getPessoaFisica().getId(),false);
			
			if (isMembroComissaoVisita(eventosSAEMembroVisita)){
				
				RelacionamentoPessoa rp = null;
				
				if (getDao(ConsultasSAEDao.class).existeConsultorByPessoaAndIdEvento(usuario.getPessoaFisica().getId(), ids))
					rp = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoaTipoSubPapelTipoSuperPapelTipoRelacionamento(usuario.getPessoaFisica().getId(),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
				
				if(ValidatorUtil.isNotEmpty(rp)){
					List<AreaAvaliacao> areas = contextoDao.findAreasConsultor(rp.getId());
					
					for(EventoSAE e : eventosSAE){
						AreaAvaliacao a = new AreaAvaliacao(e.getIdArea(), e.getNomeArea());
						if(!areas.contains(a))
							areas.add(a);
					}
					
					Consultor cons = new Consultor(rp);
					cons.setAreasAvaliacao(areas);
					cons.setEventosSAE(SucupiraUtil.getIdsObjetos(eventosSAE, "id"));
					usuario.setConsultor(cons);
					
					dados.setConsultor(true);
					usuario.addGrupo(getConfiguracaoGrupo(Grupo.CONSULTOR_AREA));
					usuario.addAcessoModulo(Modulo.PORTAL_CONSULTOR);
				}
			}
		}
	}
	
	/**
	 * Verifica se o consultor é membro de comissão
	 * 
	 * @param eventosSAE
	 * @return
	 */
	private boolean isMembroComissaoVisita(List<EventoSAE> eventosSAE){
		boolean consultorVisita = false;
		
		if (ValidatorUtil.isNotEmpty(eventosSAE)){
			List<Long> idsEventos = SucupiraUtil.getIdsObjetos(eventosSAE, "id");
			
			TipoSituacaoSubDiligenciaAdapter tipo = FacadeFabricaDominio.getFabricaAvaliacao().newTipoSituacaoSubDiligencia();
			
			List<Long> idsSituacao = new ArrayList<Long>();
			idsSituacao.add(tipo.aguardandoDefinicaoDataVisita());
			idsSituacao.add(tipo.aguardandoRelatorioConsultor());
			idsSituacao.add(tipo.pendenteHomologacaoProReitor());
			idsSituacao.add(tipo.pendenteHomCoordArea());
			idsSituacao.add(tipo.retornadoProReitor());
			
			consultorVisita = FacadeFabricaDao.getFabricaAvaliacao().getClientelaVisitaDao().isConsultorVisita(null, null, null, idsSituacao, 0, 0, idsEventos);
		}
		
		return consultorVisita;
	}
	
}