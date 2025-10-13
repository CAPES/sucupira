package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.PessoaJuridicaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Responsável por centralizar os autocompletes mais utilizados, desde que não necessitem de métodos de sessão
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@RequestScoped
public class AutocompleteMBean extends ProgramaIesMBean{
	
	/**
	 * Autocomplete de pessoas de acordo com o nome/CPF e o seu programa atual
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> pessoasByPrograma(String cpfNome, long idPrograma) throws Exception{
		return toSelectItens(getDao(PessoaDao.class).findByNomeCpfPrograma(cpfNome, idPrograma), "id", "nomeCpf");
	}
	
	/**
	 * Autocomplete de todos os financiadores
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> financiadores(String cpfNome) throws Exception{
		return toSelectItens(getDao(FinanciadorDao.class).findByNomeTipoPrograma(cpfNome, 0, 0, false, false), "id", "pessoa.nmPessoa");
	}
	
	/**
	 * Autocomplete dos programas de pós-graduação
	 * 
	 * @param codigoNome
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> programas(String codigoNome) throws Exception{
		return toSelectItens(getDao(ProgramaDao.class).findCodigoNome(codigoNome, true), "id", "descricao");
	}
	
	/**
	 * Autocomplete dos programas
	 * 
	 * @param codigoNome
	 * @param idIes
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> programas(String codigoNome, Long idIes) throws Exception{
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		List<ProgramaInstituicaoEnsino> programasIes = getDao(ProgramaDao.class).findCodigoNomeIes(codigoNome,idIes);
		
		for(ProgramaInstituicaoEnsino pIes : programasIes) {			
			SelectItem item;			
			if(pIes.getPrincipal()) {
				item = new SelectItem(pIes.getId(), pIes.getPrograma().getDescricao());
			} else {
				item = new SelectItem(pIes.getId(), pIes.getPrograma().getDescricao() + " (REDE) ");
			}			
			itens.add(item);
		}
		return itens;
		
	}
	
	/**
	 * Autocomplete de instituições de ensino retornando o padrão do método {@link InstituicaoEnsino#getCodigoNome()}.
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> instituicaoEnsino(String codigoSiglaNome) throws Exception{
		return toSelectItens(getDao(InstituicaoEnsinoDao.class).findCodigoSiglaNome(codigoSiglaNome, null), "id", "codigoNome");
	}
	
	/**
	 * Autocomplete de instituições de ensino retornando o padrão do método {@link InstituicaoEnsino#getNomeSigla()}.
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> instituicaoEnsinoNomeSigla(String codigoSiglaNome) throws Exception{
		return toSelectItens(getDao(InstituicaoEnsinoDao.class).findCodigoSiglaNome(codigoSiglaNome, null), "id", "nomeSigla");
	}
	
	/**
	 * Autocomplete de areas de conhecimento
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> areaConhecimento(String nome) throws Exception{
		return toSelectItens(getDao(AreaConhecimentoDao.class).findByNomeCodigoTipo(nome, null, true), "id", "nome");
	}
	
	/**
	 * Autocomplete de áreas de avaliação
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> areaAvaliacao(String nome) throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findProjetadoByNomeCodigoTipo(nome), "id", "nome");		
	}
	
	/**
	 * Autocomplete de pessoas por categoria
	 * @param nome
	 * @param idTipoPapelPessoa
	 * @param ano
	 * @param dataConsulta
	 * @param idPrograma
	 * @param trazerInativos
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> pessoasByCategoria(String nome, long idTipoPapelPessoa, int ano, Date dataConsulta, long idPrograma, boolean trazerInativos) throws Exception{
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		List<Discente> discentes = null;
		List<Docente> docentes = null;
		List<ParticipanteProgramaIes> participantes = null;
		long idIes = getIesAtual().getId();

		if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_DOCENTE) {
			docentes = getDao(DocenteDao.class).findByPessoaPrograma(nome, idPrograma, 0, dataConsulta,  trazerInativos);
		} else if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE){
			discentes = getDao(DiscenteDao.class).findByPessoaProgramaAnoIes(nome, idPrograma, trazerInativos, 0, dataConsulta, null);
		}else if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO){
			participantes = getDao(ParticipanteExternoDao.class).findByNomeCpfProgramaAno(nome, idPrograma, 0, dataConsulta, 0, trazerInativos);
		} else if (idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR)
			return toSelectItens(getDao(PosDocDao.class).findGeral(ano, null, null, null, idPrograma, nome, null, null), "id", "pessoa.nmPessoa");
        else if (idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_EGRESSO) {
            return toSelectItens(getDao(EgressoDao.class).findGeral(0, nome, null, null, getProgramaAtual().getId(),null,true,null, false, true), "id", "descricaoEgressoNivel");
        }

		if(ValidatorUtil.isNotEmpty(docentes)){
			for(Docente d : docentes) {
				SelectItem item = new SelectItem();
				item.setValue(d.getId());
				item.setLabel(d.getPessoa().getNmPessoa());
				itens.add(item);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(discentes)){
			for(Discente d : discentes) {
				SelectItem item = new SelectItem();
				item.setValue(d.getId());
				item.setLabel(d.getPessoa().getNmPessoa() +" - "+d.getGrauAcademico().getDenominacao());
				itens.add(item);
			}
		}
			
		if(ValidatorUtil.isNotEmpty(participantes)){
			for(ParticipanteProgramaIes p : participantes) {
				SelectItem item = new SelectItem();
				item.setValue(p.getId());
				item.setLabel(p.getPessoa().getNmPessoa());
				itens.add(item);
			}
		}

		return itens;
	}
	
	/**
	 * Autocomplete de pessoas por categoria
	 * @param nome
	 * @param idTipoPapelPessoa
	 * @param ano
	 * @param dataConsulta
	 * @param idPrograma
	 * @param trazerInativos
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> pessoasByCategoriaRelacionamento(String nome, long idTipoPapelPessoa, int ano, Date dataConsulta, long idPrograma, boolean trazerInativos) throws Exception{
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		List<Discente> discentes = null;
		List<Docente> docentes = null;
		List<ParticipanteProgramaIes> participantes = null;
		
		if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_DOCENTE) {
			docentes = getDao(DocenteDao.class).findByPessoaProgramaAno(nome, idPrograma, ano, dataConsulta, 0, 0, trazerInativos);
		} else if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE){
			discentes = getDao(DiscenteDao.class).findByPessoaProgramaAnoIes(nome, idPrograma, trazerInativos, ano, dataConsulta, null);
		}else if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO){
			participantes = getDao(ParticipanteExternoDao.class).findByNomeCpfProgramaAno(nome, idPrograma, ano, dataConsulta, 0, trazerInativos);
		}else if(idTipoPapelPessoa == TipoPapelPessoa.TODOS){
			discentes = getDao(DiscenteDao.class).findByPessoaProgramaAnoIes(nome, idPrograma, trazerInativos, ano, null, null);
			docentes = getDao(DocenteDao.class).findByPessoaProgramaAno(nome, idPrograma, ano, null, 0, 0, trazerInativos);
			participantes = getDao(ParticipanteExternoDao.class).findByNomeCpfProgramaAno(nome, idPrograma, ano, null, 0, trazerInativos);
		}
		
		if(ValidatorUtil.isNotEmpty(docentes)){
			for(Docente d : docentes) {				
				SelectItem item = new SelectItem();
				item.setValue(d.getRelacionamentoPessoa().getId());
				item.setLabel(d.getPessoa().getNmPessoa() + " (DOCENTE)");
				itens.add(item);
			}	
		}
		
		if(ValidatorUtil.isNotEmpty(discentes)){
			for(Discente d : discentes) {				
				SelectItem item = new SelectItem();
				item.setValue(d.getRelacionamentoPessoa().getId());
				item.setLabel(d.getPessoa().getNmPessoa() + " (DISCENTE - "+d.getGrauAcademico().getDenominacao()+")");
				itens.add(item);
			}				
		}
		
		if(ValidatorUtil.isNotEmpty(participantes)){
			for(ParticipanteProgramaIes p : participantes) {
				SelectItem item = new SelectItem();
				item.setValue(p.getRelacionamentoPessoa().getId());
				item.setLabel(p.getPessoa().getNmPessoa() + " (PARTICIPANTE EXTERNO)");
				itens.add(item);
			}		
		}
		
		return itens;
	}
	
	public List<SelectItem> pessoasJuridicas(String nome){
		return toSelectItens(getDao(PessoaJuridicaDao.class).findByNome(nome), "id", "descricao");
	}
}
