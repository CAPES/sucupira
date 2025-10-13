package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;

/**
 * Handler responsável por extrair as informações dos Participantes Externos para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosParticipanteExterno extends AbstractExecutorColetaDados {

	@Inject
	private DadosColetaDao coletaDao;
	
	@Inject
	private ParticipanteColetaDao partExternoDao;
	
	@Inject
	private SicaBolsaDao sicaBolsaDao;
	
	@Override
	public void executarColetaDados() throws SQLException {

		List<ParticipanteProgramaIes> participantes = partExternoDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), 0);
        List<ParticipanteProgramaIes> partAssociadosProdColetada = partExternoDao.findParticipanteProgIesProjetosAssociadosProducaoColetada(getIdPrograma(), getAnoBaseCalendario());

        List<ParticipanteProgramaIes> somentePartAssociadosProdColetada = new ArrayList<ParticipanteProgramaIes>();
        for(ParticipanteProgramaIes p : partAssociadosProdColetada) {
            if( ! participantes.contains(p)) {
                somentePartAssociadosProdColetada.add(p);

            }
        }

        List<ParticipanteProgramaIes> participantesSalvar = new ArrayList<ParticipanteProgramaIes>();
        for(ParticipanteProgramaIes ppies : participantes) {
            participantesSalvar.add(ppies);
        }
        participantesSalvar.addAll(somentePartAssociadosProdColetada);

		if(isNotEmpty(participantesSalvar)){
			
			InformacoesContextoEnvioColeta info = preencherInfo(participantes,somentePartAssociadosProdColetada);
			
			for(ParticipanteProgramaIes p : participantesSalvar){
				
				if(!validate(info, p,partAssociadosProdColetada)){
					continue;
				}
				
				AddParticipanteExterno addParticipante = coletarParticipanteExterno(p, 
																					info.getEmailsPessoa().get(p.getPessoa()), 
																					info.getIdentificadoresPessoa().get(p.getPessoa()),
																					info.getPessoaSicaBolsa().get(p.getPessoa()),
																					info.getAbreviaturasPessoa().get(p.getPessoa()));
				
				coletarTituloPessoaFisica(	info.getTitulosPessoa().get(p.getPessoa()), 
											addParticipante);
				
				coletarIesOrigem(p.getInstituicaoEnsinoOrigem(), addParticipante);
				
				List<AddTipoParticipacao> listaAddTipo = coletarTipoParticipacao(info.getTiposParticipacaoParticipante().get(p), addParticipante);
				addParticipante.setTiposParticipacao(listaAddTipo);
				
				getDadosEnvioColeta().getListaAddParticipanteExterno().add(addParticipante);
			}
			
		}
		
	}

	/**
	 * Valida o participante externo para a coleta
	 * @param info
	 * @param p
	 * @return
	 */
	private boolean validate(InformacoesContextoEnvioColeta info, ParticipanteProgramaIes p, List<ParticipanteProgramaIes> partAssociadosProdColetada) {
		return 	info.getIdentificadoresPessoa().containsKey(p.getRelacionamentoPessoa().getPessoaFisica()) && 
				(info.isPossuiAtividade(p) || info.isPosDoc(p) || partAssociadosProdColetada.contains(p));
	}

	/**
	 * Coleta os dados do participante externo
	 * @param p
	 * @param email
	 * @param ident
	 * @param sicaBolsa
	 * @param nomeAbnt
	 * @return
	 */
	public AddParticipanteExterno coletarParticipanteExterno(ParticipanteProgramaIes p, String email, IdentificadorRegistrado ident, SicaBolsa sicaBolsa, NomeAbnt nomeAbnt) {
		AddParticipanteExterno addParticipante = new AddParticipanteExterno();
		addParticipante.setAddProgramaIes(new AddProgramaIes());

		addParticipante.getAddProgramaIes().setIdIes(p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId());
		
		PessoaFisica pessoa = p.getRelacionamentoPessoa().getPessoaFisica();
		addParticipante.setIdPessoa(pessoa.getId());
		addParticipante.setIdParticipanteProgramaIes(p.getId());
		addParticipante.setNome(pessoa.getNmPessoa());
		addParticipante.setSexo(pessoa.getTpGenero());
		addParticipante.setDataNascimento(pessoa.getDtNascimento());
		addParticipante.setIdNacionalidade(pessoa.getPais().getId());
		addParticipante.setNacionalidade(pessoa.getPais().getNmPais());
		addParticipante.setEmail(email);
		
		addParticipante.setIdTipoDocumento(ident.getTipoIdentificadorRegistrado().getId());
		addParticipante.setTipoDocumento(ident.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
		addParticipante.setNumeroDocumento(ident.getNumeroIdentificadorRegistrado());
		addParticipante.setNumeroORCid(p.getPessoaFisica().getNumeroOrcid());
		
		if(!ValidatorUtil.isEmpty(ident.getPaisExpedidor())){
			addParticipante.setIdPaisDocumento(ident.getPaisExpedidor().getId());
			addParticipante.setPaisDocumento(ident.getPaisExpedidor().getNmPais());
		}
		
		if(nomeAbnt != null){
			addParticipante.setAbreviatura(nomeAbnt.getNmAbreviadoAbnt());
		}
		
		if(sicaBolsa != null){
			addParticipante.setCategoriaBolsaProdutividade(sicaBolsa.getCategoria());
		}
		
		return addParticipante;
	}

	/**
	 * Preenche os dados necessários para a coleta
	 * @param participantes
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInfo(List<ParticipanteProgramaIes> participantes, List<ParticipanteProgramaIes> somentePartAssociadosProdColetada) {
		
		HashSet<Long> idsPessoa = new HashSet<Long>();
		HashSet<Long> idsParticipante = new HashSet<Long>();
        HashSet<Long> idsParticipanteAssociadosProd = new HashSet<Long>();
		
		for(ParticipanteProgramaIes p : participantes){
			idsPessoa.add(p.getRelacionamentoPessoa().getPessoaFisica().getId());
			idsParticipante.add(p.getId());
		}

        for(ParticipanteProgramaIes p : somentePartAssociadosProdColetada){
            idsPessoa.add(p.getRelacionamentoPessoa().getPessoaFisica().getId());
            idsParticipanteAssociadosProd.add(p.getId());
        }
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		
		info.setTitulosPessoa(coletaDao.findTituloMaisRecenteByPessoa(idsPessoa,getAnoBaseCalendario()));
		info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoa));
		info.setAbreviaturasPessoa(coletaDao.findAbreviaturasByPessoa(idsPessoa));
		info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoa));

        info.setPessoaSicaBolsa(sicaBolsaDao.findByPessoa(idsPessoa));

		info.setTiposParticipacaoParticipante(partExternoDao.findTiposParticipacao(idsParticipante, getAnoBaseCalendario()));

		if(ValidatorUtil.isNotEmpty(idsParticipanteAssociadosProd)) {
            info.getTiposParticipacaoParticipante().putAll(partExternoDao.findTiposParticipacao(idsParticipanteAssociadosProd, 0));
        }

		info.setAtividadeParticipante(partExternoDao.findExistenciaParticipacao(idsParticipante, getIdPrograma(), getAnoBaseCalendario()));

        for(ParticipanteProgramaIes p : somentePartAssociadosProdColetada){
            info.getAtividadeParticipante().put(p,true);
        }
		
		return info;
	}

	/**
	 * Coleta os dados sobre o título do participante externo
	 * @param titulo
	 * @param addParticipante
	 */
	public void coletarTituloPessoaFisica(TituloPessoaFisica titulo, AddParticipanteExterno addParticipante) {
		
		if(isNotEmpty(titulo)){
			addParticipante.setIdGrauAcademico(titulo.getGrauAcademico().getId());
			addParticipante.setNmGrauAcademico(titulo.getGrauAcademico().getNome());
			addParticipante.setDataInicioTitulacao(titulo.getDataInicioTitulo());
			addParticipante.setDataFimTitulacao(titulo.getDataFimTitulo());
			
			if(isNotEmpty(titulo.getAreaConhecimento())){
				addParticipante.setIdAreaFormacao(titulo.getAreaConhecimento().getId());
				addParticipante.setCodigoAreaFormacao(titulo.getAreaConhecimento().getCodigo());
				addParticipante.setNomeAreaFormacao(titulo.getAreaConhecimento().getNome());
			}
			
			if(isNotEmpty(titulo.getInstituicaoEnsino())){
				addParticipante.setIdIesTitulacao(titulo.getInstituicaoEnsino().getId());
				addParticipante.setSiglaIesTitulacao(titulo.getInstituicaoEnsino().getSgInstituicaoEnsino());
				addParticipante.setNomeIesTitulacao(titulo.getInstituicaoEnsino().getNmPessoa());
				addParticipante.setIdPaisIesTitulacao(titulo.getInstituicaoEnsino().getPais().getId());
				addParticipante.setPaisIesTitulacao(titulo.getInstituicaoEnsino().getPais().getNmPais());
			}
		}
		
	}

	/**
	 * Coleta a IES de origem do participante
	 * @param iesOrigem
	 * @param addParticipante
	 */
	public void coletarIesOrigem(InstituicaoEnsino iesOrigem, AddParticipanteExterno addParticipante) {
		if(!ValidatorUtil.isEmpty(iesOrigem)){
			addParticipante.setIdIesOrigem(iesOrigem.getId());
			addParticipante.setSiglaIesOrigem(iesOrigem.getSgInstituicaoEnsino());
			addParticipante.setNomeIesOrigem(iesOrigem.getNmPessoa());
			addParticipante.setIdPaisIesOrigem(iesOrigem.getPais().getId());
			addParticipante.setPaisIesOrigem(iesOrigem.getPais().getNmPais());
		}
	}

	/**
	 * Coleta os tipos de participação do participante
	 * @param tipos
	 * @param addParticipante
	 * @return
	 */
	public List<AddTipoParticipacao> coletarTipoParticipacao(List<TipoParticipacaoParticipanteExterno> tipos, AddParticipanteExterno addParticipante) {

		List<AddTipoParticipacao> listaAddTipoParticipacao = new ArrayList<AddTipoParticipacao>();
		
		if(isNotEmpty(tipos)){
			
			for(TipoParticipacaoParticipanteExterno tipo : tipos){
				AddTipoParticipacao addTipo = new AddTipoParticipacao();
				addTipo.setAddParticipante(addParticipante);
				addTipo.setIdTipoParticipacao(tipo.getTipoParticipacao().getId());
				addTipo.setIdTipoPartParticipante(tipo.getId());
				addTipo.setTipoParticipacao(tipo.getTipoParticipacao().getNome());
				addTipo.setDataInicio(tipo.getDataInicio());
				addTipo.setDataFim(tipo.getDataFim());
				
				listaAddTipoParticipacao.add(addTipo);
			}
			
		}
		
		return listaAddTipoParticipacao;
	}


}
