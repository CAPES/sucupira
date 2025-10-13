package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoTelefoneDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIdioma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;

/**
 * MBean responsável pela geração do relatório de conferência dos dados cadastrais
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioDadosCadastraisConferenciaMBean")
@RequestScoped
public class RelatorioDadosCadastraisConferenciaMBean extends TemplateRelatorioProgramaMBean<Programa>{

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioDadosCadastrais";
	
	/** Representa uma lista de programas associados as Instituições de Ensino */
	private List<ProgramaInstituicaoEnsino> listaProgramIes = new ArrayList<ProgramaInstituicaoEnsino>();
	
	/** Tipo de Regime Letivo do programa em um determinado ano */
	private ProgramaTipoRegimeLetivo programaTipoRegimeLetivo;
	
	/**
	 * Método responsável pela realização das consultas
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaInstituicao, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException {
		programaIes = programaInstituicao;		
		
		programaTipoRegimeLetivo = getDao(ProgramaTipoRegimeLetivoDao.class).findByProgramaAno(programaIes.getPrograma().getId(), ano);
		
		ProgramaIdioma progIdioma = getDao(ProgramaIdiomaDao.class).findProgramaIdiomaByIdPrograma(this.programaIes.getPrograma().getId());
		if(!ValidatorUtil.isEmpty(progIdioma))
			programaIes.getPrograma().setNomeIngles(progIdioma.getNomeIngles());
		
		programaIes.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).
				findCoordenadorVigenteByProgramaIes(programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId()));
		
		programaIes.getPrograma().setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findGeral(programaIes.getPrograma().getId(), ano));
		programaIes.getPrograma().setCursos(getDao(CursoDao.class).findCursosByPrograma(programaIes.getPrograma().getId()));
		
		programaIes.getPrograma().setDataRecomendacao(null);
		for(Curso c : programaIes.getPrograma().getCursos()){
			if(ValidatorUtil.isEmpty(programaIes.getPrograma().getDataRecomendacao()))
				programaIes.getPrograma().setDataRecomendacao(c.getDataRecomendacao());
			
			if(!ValidatorUtil.isEmpty(c.getDataRecomendacao()) && c.getDataRecomendacao().before(programaIes.getPrograma().getDataRecomendacao()))
				programaIes.getPrograma().setDataRecomendacao(c.getDataRecomendacao());
		}
		
		listaProgramIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(programaIes.getPrograma().getId(),null, false);
		
		if(ValidatorUtil.isEmpty(programaIes.getPrograma().getAreasConcentracaoPrograma()) &&
				ValidatorUtil.isEmpty(programaIes.getPrograma().getCursos()) &&
				ValidatorUtil.isEmpty(listaProgramIes) ) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		for(ProgramaInstituicaoEnsino pies : listaProgramIes)
			pies.setProgramaInstituicaoEnsinoTelefone(getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findTelefonesByProgramaIes(pies.getId()));
		
		return RELATORIO;
	}

	public List<ProgramaInstituicaoEnsino> getListaProgramIes() {
		return listaProgramIes;
	}	

	public void setListaProgramIes(List<ProgramaInstituicaoEnsino> listaProgramIes) {
		this.listaProgramIes = listaProgramIes;
	}

	public ProgramaTipoRegimeLetivo getProgramaTipoRegimeLetivo() {
		return programaTipoRegimeLetivo;
	}

	public void setProgramaTipoRegimeLetivo(ProgramaTipoRegimeLetivo programaTipoRegimeLetivo) {
		this.programaTipoRegimeLetivo = programaTipoRegimeLetivo;
	}
	
}