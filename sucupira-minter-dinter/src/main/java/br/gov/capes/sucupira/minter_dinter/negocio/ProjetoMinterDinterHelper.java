package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.hibernate.Hibernate;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dao.AreaConcentracaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.CoordenadorMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DadosInstituicoesProjetoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaAreaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterCursoDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.LinhaPesquisaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.ProjetoMinterDinterAntigoDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.QuantitativoDocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinterCurso;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProjetoMinterDinterHelper extends ProcessadorSucupira{

	@Inject
	private PropostaMinterDinterDao dao;
	
	public PropostaMinterDinter carregarDadosProjeto(long idProjeto) throws DAOException {
		
		getGenericDao().checkExitencia(PropostaMinterDinter.class, idProjeto);
		
		PropostaMinterDinter projeto = dao.findProjetadaById(idProjeto);
		projeto.setDataRecomendacaoCurso(getDao(ProgramaDao.class).findDataRecomendacao(projeto.getPrograma().getId()));
		Date inicioFuncionamento = getDao(ProgramaDao.class).findDataInicioFuncionamento(projeto.getPrograma().getId());
		if (inicioFuncionamento != null)
			projeto.setAnoInicioFuncionamento(CalendarUtil.getAno(inicioFuncionamento));

		projeto.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(projeto.getPrograma().getId(), 0));
		projeto.getPrograma().setCursos(getDao(CursoDao.class).findByProgramaProjetado(projeto.getPrograma().getId()));
		projeto.setProgramaIesPromotor(getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoPrincipalByProgramaInstituicaoEnsino(projeto.getIesPromotora().getId(), projeto.getPrograma().getId()));
		if (ValidatorUtil.isNotEmpty(projeto.getProgramaIesPromotor()))
			Hibernate.initialize(projeto.getProgramaIesPromotor().getProgramaInstituicaoEnsinoTelefone());
		
		projeto.setIesPromotora(getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoPromotoraByProjeto(projeto.getId()));
		projeto.setIesReceptora(getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(projeto.getId()));
		
		projeto.setProReitorPromotora(getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId()));
		if (ValidatorUtil.isNotEmpty(projeto.getProReitorPromotora())){
			projeto.getProReitorPromotora().setPessoa(getGenericDao().findByPrimaryKey(projeto.getProReitorPromotora().getPessoa()));
			projeto.getProReitorPromotora().getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(projeto.getProReitorPromotora().getPessoa().getId()));
			projeto.getProReitorPromotora().getPessoa().setCorreioEletronico(new CorreioEletronico());
			projeto.getProReitorPromotora().getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getProReitorPromotora().getPessoa().getId()));
		}
		
		if (!ValidatorUtil.isEmpty(projeto.getIesReceptora())) {
			projeto.setProReitorReceptora(getDao(ProReitorDao.class).findByIes(projeto.getIesReceptora().getId()));
			if (ValidatorUtil.isNotEmpty(projeto.getProReitorReceptora())){
				projeto.getProReitorReceptora().setPessoa(getGenericDao().findByPrimaryKey(projeto.getProReitorReceptora().getPessoa()));
				projeto.getProReitorReceptora().getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(projeto.getProReitorReceptora().getPessoa().getId()));
				projeto.getProReitorReceptora().getPessoa().setCorreioEletronico(new CorreioEletronico());
				projeto.getProReitorReceptora().getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getProReitorReceptora().getPessoa().getId()));
			}
		}
		
		projeto.setCoordenadorPromotora(getDao(CoordenadorMinterDinterDao.class).findCoordenadorPromotoraByProjeto(projeto.getId()));
		if (ValidatorUtil.isNotEmpty(projeto.getCoordenadorPromotora())){
			Long idPessoaCoord = projeto.getCoordenadorPromotora().getPessoa().getId();
			projeto.getCoordenadorPromotora().setPessoa(getDao(PessoaDao.class).findPessoaFisicabyId(idPessoaCoord));
			projeto.getCoordenadorPromotora().getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(idPessoaCoord));
			((PessoaFisica) projeto.getCoordenadorPromotora().getPessoa()).setNomesAbreviados((getDao(NomeAbntDao.class).findAllByPessoaFisica(idPessoaCoord)));
			projeto.getCoordenadorPromotora().getPessoa().setCorreioEletronico(new CorreioEletronico());
			projeto.getCoordenadorPromotora().getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(idPessoaCoord));
		} 
		
		projeto.setCoordenadorReceptora(getDao(CoordenadorMinterDinterDao.class).findCoordenadorReceptoraByProjeto(projeto.getId()));
		if (ValidatorUtil.isNotEmpty(projeto.getCoordenadorReceptora())){
			if (ValidatorUtil.isNotEmpty(projeto.getCoordenadorReceptora().getPessoa())){
				Long idPessoaCoordR = projeto.getCoordenadorReceptora().getPessoa().getId();
				projeto.getCoordenadorReceptora().setPessoa(getDao(PessoaDao.class).findPessoaFisicabyId(idPessoaCoordR));
				projeto.getCoordenadorReceptora().getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(idPessoaCoordR));
				((PessoaFisica) projeto.getCoordenadorReceptora().getPessoa()).setNomesAbreviados((getDao(NomeAbntDao.class).findAllByPessoaFisica(idPessoaCoordR)));
				projeto.getCoordenadorReceptora().getPessoa().setCorreioEletronico(new CorreioEletronico());
				projeto.getCoordenadorReceptora().getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(idPessoaCoordR));
			} else {
				Long idPessoaPreCoordR = projeto.getCoordenadorReceptora().getPessoaFisicaPre().getId();
				projeto.getCoordenadorReceptora().setPessoaFisicaPre(getGenericDao().findByPrimaryKey(projeto.getCoordenadorReceptora().getPessoaFisicaPre()));
				projeto.getCoordenadorReceptora().getPessoaFisicaPre().setIdentificador(getDao(IdentificadorRegistradoPreDao.class).findByPessoa(idPessoaPreCoordR));
				projeto.getCoordenadorReceptora().getPessoaFisicaPre().setCorreioEletronico(getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(idPessoaPreCoordR));
			}
			
		} 
		
		projeto.inicializarListas();
		projeto.setProjetosPromotor(getDao(PropostaMinterDinterDao.class).findOutrasPropostasByPrograma(projeto.getPrograma().getId(), projeto.getId()));
		
		if (ValidatorUtil.isNotEmpty(projeto.getIesReceptora()))
			projeto.setProjetosReceptor(getDao(PropostaMinterDinterDao.class).findOutrasPropostasByIesReceptora(projeto.getIesReceptora().getId(), projeto.getId()));
		
		projeto.setProjetosAntigosReceptora(getDao(ProjetoMinterDinterAntigoDao.class).findProjetosImplantadosByProjetoMinterDinter(projeto.getId()));
		projeto.setProjetosAntigosPromotor(getDao(ProjetoMinterDinterAntigoDao.class).findProjetosSubmetidosByProjetoMinterDinter(projeto.getId()));
		
		//09/12/24 - Redmine 66148 - Aguardando definição de exibição da informação.
		List<ProjetoMinterDinterAntigo> lista = getDao(ProjetoMinterDinterAntigoDao.class).findSituacaoProjetosAntigosByIdProjeto(projeto.getId());
		for (ProjetoMinterDinterAntigo projetoMinterDinterAntigo : lista) {
			projeto.setProjetoAprovado(projetoMinterDinterAntigo.isProjetoAprovado());
			projeto.setDescricaoExecucao(projetoMinterDinterAntigo.getDescricaoExecucao());
		}
		
		List<ProgramaMinterDinter> pp = getDao(ProgramaMinterDinterDao.class).findByPrograma(projeto.getPrograma().getId(), null);
		List<ProgramaMinterDinter> pr = new ArrayList<ProgramaMinterDinter>();
		if (ValidatorUtil.isNotEmpty(projeto.getIesReceptora()))
			pr = getDao(ProgramaMinterDinterDao.class).findGeral(false,null,0, null, 0, 0, 0, projeto.getIesReceptora().getId(), null, null, 0, null);
		
		for (ProgramaMinterDinter p : pp){
			boolean jaAdd = false;
			for (PropostaMinterDinter pro : projeto.getProjetosPromotor()){
				if (p.getCodigoProposta().trim().equals(pro.getNumeroAno().trim()))
					jaAdd = true;
			}
			if (!jaAdd)
				projeto.getProgramasPromotor().add(p);
		}
		
		for (ProgramaMinterDinter p : pr){
			boolean jaAdd = false;
			for (PropostaMinterDinter pro : projeto.getProjetosReceptor()){
				if (p.getCodigoProposta().trim().equals(pro.getNumeroAno().trim()))
					jaAdd = true;
			}
			if (!jaAdd)
				projeto.getProgramasReceptor().add(p);
		}
		
		projeto.setAreasConcentracao(getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(projeto.getId()));
		projeto.setLinhasPesquisa(getDao(LinhaPesquisaMinterDinterDao.class).findByProjeto(projeto.getId()));
		
		projeto.setDocentesPromotora(getDao(DocenteMinterDinterDao.class).findDocentesPromotoraByProjeto(projeto.getId()));
		if (!projeto.getDocentesPromotora().isEmpty()){
			
			List<Long> idsPessoa = SucupiraUtil.getIdsObjetos(projeto.getDocentesPromotora(), "pessoaFisica.id");
			Map<Long, PessoaFisica> pessoas = getDao(PessoaFisicaDao.class).findPessoaFisicabyIds(idsPessoa);
			Map<Long, IdentificadorRegistrado> identificadores = getDao(IdentificadorRegistradoDao.class)
					.findIdentificadorByPessoaTipoDocumento(idsPessoa,TipoIdentificadorRegistrado.CPF,TipoIdentificadorRegistrado.PASSAPORTE);
			Map<Long, String> emails = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoa, TipoFinalidadeEndereco.CONTATO);
			Map<Long, List<NomeAbnt>> abreviaturas = getDao(NomeAbntDao.class).findAbreviaturasByPessoas(idsPessoa);
			
			Map<Long, List<QuantitativoDocenteMinterDinter>> mapaQuantitativo = getDao(QuantitativoDocenteMinterDinterDao.class)
					.findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(projeto.getDocentesPromotora()));
			
			for (DocenteMinterDinter d : projeto.getDocentesPromotora()){
				if (pessoas.containsKey(d.getPessoaFisica().getId()))
					d.setPessoaFisica(pessoas.get(d.getPessoaFisica().getId()));
				if (identificadores.containsKey(d.getPessoaFisica().getId()))
					d.getPessoaFisica().setIdentificadorRegistrado(identificadores.get(d.getPessoaFisica().getId()));
				if (emails.containsKey(d.getPessoaFisica().getId()))
					d.getPessoaFisica().setCorreioEletronico(new CorreioEletronico(emails.get(d.getPessoaFisica().getId())));
				if (abreviaturas.containsKey(d.getPessoaFisica().getId()))
					d.getPessoaFisica().setNomesAbreviados(abreviaturas.get(d.getPessoaFisica().getId()));
				if (mapaQuantitativo.containsKey(d.getId()))
					d.setQuantitativos(mapaQuantitativo.get(d.getId()));
			}
		}
		
		projeto.setDocentesReceptora(getDao(DocenteMinterDinterDao.class).findDocentesReceptoraByProjeto(projeto.getId()));
		if (!projeto.getDocentesReceptora().isEmpty()){
			
			List<Long> idsPessoa = SucupiraUtil.getIdsObjetos(projeto.getDocentesReceptora(), "pessoaFisica.id");
			Map<Long, PessoaFisica> pessoas = getDao(PessoaFisicaDao.class).findPessoaFisicabyIds(idsPessoa);
			Map<Long, IdentificadorRegistrado> identificadores = getDao(IdentificadorRegistradoDao.class)
					.findIdentificadorByPessoaTipoDocumento(idsPessoa,TipoIdentificadorRegistrado.CPF,TipoIdentificadorRegistrado.PASSAPORTE, TipoIdentificadorRegistrado.ORCID);
			Map<Long, String> emails = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoa, TipoFinalidadeEndereco.CONTATO);
			Map<Long, List<NomeAbnt>> abreviaturas = getDao(NomeAbntDao.class).findAbreviaturasByPessoas(idsPessoa);
			
			Map<Long, List<QuantitativoDocenteMinterDinter>> mapaQuantitativo = getDao(QuantitativoDocenteMinterDinterDao.class)
					.findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(projeto.getDocentesReceptora()));
			
			for (DocenteMinterDinter d : projeto.getDocentesReceptora()){
				if (pessoas.containsKey(d.getPessoaFisica().getId()))
					d.setPessoaFisica(pessoas.get(d.getPessoaFisica().getId()));
				if (identificadores.containsKey(d.getPessoaFisica().getId()))
					d.getPessoaFisica().setIdentificadorRegistrado(identificadores.get(d.getPessoaFisica().getId()));
				if (emails.containsKey(d.getPessoaFisica().getId()))
					d.getPessoaFisica().setCorreioEletronico(new CorreioEletronico(emails.get(d.getPessoaFisica().getId())));
				if (abreviaturas.containsKey(d.getPessoaFisica().getId()))
					d.getPessoaFisica().setNomesAbreviados(abreviaturas.get(d.getPessoaFisica().getId()));
				if (mapaQuantitativo.containsKey(d.getId()))
					d.setQuantitativos(mapaQuantitativo.get(d.getId()));
			}
		}
		
		projeto.setDisciplinas(getDao(DisciplinaMinterDinterDao.class).findByProjeto(projeto.getId(), false));
		
		if (!projeto.getDisciplinas().isEmpty()) {
			Map<Long, List<DisciplinaAreaMinterDinter>> mapaDisciplinaArea = getDao(DisciplinaAreaMinterDinterDao.class)
					.findByDisciplinas(SucupiraUtil.getIdsObjetos(projeto.getDisciplinas()));
			
			Map<Long, List<DisciplinaMinterDinterCurso>> mapaDisciplinaCurso = getDao(DisciplinaMinterDinterCursoDao.class)
					.findByDisciplinas(SucupiraUtil.getIdsObjetos(projeto.getDisciplinas()));
			
			Map<Long, List<DocenteDisciplinaMinterDinter>> mapaDisciplinaDocente = getDao(DocenteDisciplinaMinterDinterDao.class)
					.findByDisciplinaMinterDinter(SucupiraUtil.getIdsObjetos(projeto.getDisciplinas()));
			
			for (DisciplinaMinterDinter d : projeto.getDisciplinas()){
				if (mapaDisciplinaArea.containsKey(d.getId()))
					d.setDisciplinaAreas(mapaDisciplinaArea.get(d.getId()));
				else
					d.setDisciplinaAreas(new ArrayList<DisciplinaAreaMinterDinter>());
				
				if (mapaDisciplinaCurso.containsKey(d.getId()))
					d.setDisciplinaCurso(mapaDisciplinaCurso.get(d.getId()));
				else
					d.setDisciplinaCurso(new ArrayList<DisciplinaMinterDinterCurso>());
				
				if (mapaDisciplinaDocente.containsKey(d.getId()))
					d.setDisciplinaDocente(mapaDisciplinaDocente.get(d.getId()));
				else
					d.setDisciplinaDocente(new ArrayList<DocenteDisciplinaMinterDinter>());
			}
		}
		
		projeto.setDocenteDisciplina(getDao(DocenteDisciplinaMinterDinterDao.class).findByProjeto(projeto.getId()));
		
		return projeto;
	}
	
	public List<DocumentoMinterDinter> carregarDocumentosProjeto(long idProjeto) throws DAOException {
		getGenericDao().checkExitencia(PropostaMinterDinter.class, idProjeto);
		return dao.findByField(DocumentoMinterDinter.class, "proposta.id", idProjeto);
	}
	
	public List<PropostaSituacaoMinterDinter> carregarHistoricoProjeto(long idProjeto) {
		getGenericDao().checkExitencia(PropostaMinterDinter.class, idProjeto);
		return getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoByProjeto(idProjeto);
	}
	
}
