package br.gov.capes.sucupira.minter_dinter.negocio;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.QuantitativoDocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.InfraestruturaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.relatorio.RelatorioProjetoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.CoordenacaoPromotora;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.CoordenacaoReceptora;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.CorpoDocentePromotor;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.CorpoDocenteReceptor;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.CronogramaProjeto;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.DescricaoProjeto;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.DisciplinasProjeto;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.IdentificacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.InfraestruturaReceptora;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.InstituicoesParticipantes;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.PlanejamentoProjeto;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.PlanoAcademico;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.ProjetosImplementados;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.ProjetosSubmetidos;
import br.gov.capes.sucupira.minter_dinter.relatorio.componente.QuantitativoCorpoDocente;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações de regra negócio de geração de relatório de Projeto Minter/Dinter
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioProjetoMinterDinter extends ProcessadorSucupira {

	@Inject
	private ProjetoMinterDinterHelper projetoHelper;
	
	@Inject
	private PropostaMinterDinterDao dao;
	
	/**
	 * Método responsável pela geração de relatório
	 * 
	 * @param projeto
	 * @return
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws NegocioException 
	 * @throws Exception
	 */
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(PropostaMinterDinter projeto) throws DAOException, SQLException, IOException, NegocioException {
		
		projeto = projetoHelper.carregarDadosProjeto(projeto.getId());

		PropostaMinterDinter descricaoOferta = getDao(PropostaMinterDinterDao.class).findDadosDescricaoOrientacaoCronogramaProjeto(projeto.getId());
		projeto.setOferta(descricaoOferta.getOferta());
		
		for (ProjetoMinterDinterAntigo projetoMinterDinterAntigo : projeto.getProjetosAntigosPromotor()) {
			projeto.setProjetoAprovado(projetoMinterDinterAntigo.isProjetoAprovado());
			projeto.setDescricaoExecucao(projetoMinterDinterAntigo.getDescricaoExecucao());
		}
		
		List<Long> idsDocentes = new ArrayList<Long>();
		List<Long> idsPessoas = new ArrayList<Long>();
		for (DocenteMinterDinter docMD : projeto.getDocentesPromotora()){
			idsDocentes.add(docMD.getId());
			idsPessoas.add(docMD.getPessoaFisica().getId());
		}
		
		if (!ValidatorUtil.isEmpty(idsDocentes) && !ValidatorUtil.isEmpty(idsPessoas)){
			
			Map<Long, String> emails = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoas, TipoFinalidadeEndereco.CONTATO);
			Map<Long, TituloPessoaFisica> titulacoes = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(idsPessoas, null);
			Map<Long, List<NomeAbnt>> abreviaturas = getDao(NomeAbntDao.class).findAbreviaturasByPessoas(idsPessoas);
			
			Map<Long,List<QuantitativoDocenteMinterDinter>> mapaQuantPromotor = getDao(QuantitativoDocenteMinterDinterDao.class).findByDocentesMinterDinter(idsDocentes);
			
			for (DocenteMinterDinter docMD : projeto.getDocentesPromotora()){
				if (titulacoes.containsKey(docMD.getPessoaFisica().getId()))
					docMD.getPessoaFisica().setTituloPessoaFisica(titulacoes.get(docMD.getPessoaFisica().getId()));
				if (emails.containsKey(docMD.getPessoaFisica().getId()))
					docMD.getPessoaFisica().setEmail(emails.get(docMD.getPessoaFisica().getId()));
				if (abreviaturas.containsKey(docMD.getPessoaFisica().getId()))
					docMD.getPessoaFisica().setNomesAbreviados(abreviaturas.get(docMD.getPessoaFisica().getId()));
				if (mapaQuantPromotor.containsKey(docMD.getId()))
					docMD.setQuantitativos(mapaQuantPromotor.get(docMD.getId()));
			}
			
		}
		
		idsPessoas = new ArrayList<Long>();
		idsDocentes = new ArrayList<Long>();
		for (DocenteMinterDinter docMD : projeto.getDocentesReceptora()){
			idsPessoas.add(docMD.getPessoaFisica().getId());
			idsDocentes.add(docMD.getId());
		}
		
		Map<Long,List<QuantitativoDocenteMinterDinter>> mapaQuantReceptor = new HashMap<Long, List<QuantitativoDocenteMinterDinter>>();
		if (ValidatorUtil.isNotEmpty(idsDocentes))
			mapaQuantReceptor = getDao(QuantitativoDocenteMinterDinterDao.class).findByDocentesMinterDinter(idsDocentes);
		
		if (!ValidatorUtil.isEmpty(idsPessoas)){
			
			Map<Long, String> emails = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoas, TipoFinalidadeEndereco.CONTATO);
			Map<Long, TituloPessoaFisica> titulacoes = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(idsPessoas, null);
			Map<Long, List<NomeAbnt>> abreviaturas = getDao(NomeAbntDao.class).findAbreviaturasByPessoas(idsPessoas);
			
			for (DocenteMinterDinter docMD : projeto.getDocentesReceptora()){
				if (titulacoes.containsKey(docMD.getPessoaFisica().getId()))
					docMD.getPessoaFisica().setTituloPessoaFisica(titulacoes.get(docMD.getPessoaFisica().getId()));
				if (emails.containsKey(docMD.getPessoaFisica().getId()))
					docMD.getPessoaFisica().setEmail(emails.get(docMD.getPessoaFisica().getId()));
				if (abreviaturas.containsKey(docMD.getPessoaFisica().getId()))
					docMD.getPessoaFisica().setNomesAbreviados(abreviaturas.get(docMD.getPessoaFisica().getId()));
				
				if (mapaQuantReceptor.containsKey(docMD.getId()))
					docMD.setQuantitativos(mapaQuantReceptor.get(docMD.getId()));

			}
			
		}
		
		InfraestruturaMinterDinter infraestrutura = getDao(PropostaMinterDinterDao.class).findInfraestruturaByProjeto(projeto.getId());
		if (infraestrutura != null){
			if (!ValidatorUtil.isEmpty(infraestrutura.getLaboratorios()))
				infraestrutura.setLaboratorios(infraestrutura.getLaboratorios().replaceAll("\r", ""));

			if (!ValidatorUtil.isEmpty(infraestrutura.getBiblioteca()))
				infraestrutura.setBiblioteca(infraestrutura.getBiblioteca().replaceAll("\r", ""));
			
			if (!ValidatorUtil.isEmpty(infraestrutura.getOutros()))
				infraestrutura.setOutros(infraestrutura.getOutros().replaceAll("\r", ""));
		}
		
		projeto.setInfraestrutura(infraestrutura);
		

		SucupiraTempFile pdf = null;
		try {
			RelatorioProjetoMinterDinter gerador = new RelatorioProjetoMinterDinter(projeto);
			gerador.addSubRelatorio(new InstituicoesParticipantes(projeto));
			gerador.addSubRelatorio(new IdentificacaoProjeto(projeto));
			if (!projeto.isInternacional()){
				if (ValidatorUtil.isNotEmpty(projeto.getProjetosPromotor()) || ValidatorUtil.isNotEmpty(projeto.getProjetosAntigosPromotor()))
					gerador.addSubRelatorio(new ProjetosSubmetidos(projeto.getProjetosPromotor(), projeto.getProgramasPromotor(), projeto.getProjetosAntigosPromotor()));
				if (ValidatorUtil.isNotEmpty(projeto.getProjetosReceptor()) || ValidatorUtil.isNotEmpty(projeto.getProjetosAntigosReceptora()))
					gerador.addSubRelatorio(new ProjetosImplementados(projeto.getProjetosReceptor(), projeto.getProgramasReceptor(), projeto.getProjetosAntigosReceptora()));
			}
			gerador.addSubRelatorio(new CoordenacaoPromotora(projeto.getProReitorPromotora(), projeto.getCoordenadorPromotora(), projeto.getProgramaIesPromotor()));
			gerador.addSubRelatorio(new CoordenacaoReceptora(projeto.getProReitorReceptora(), projeto.getCoordenadorReceptora(), projeto.getIesReceptora()));
			gerador.addSubRelatorio(new DescricaoProjeto(projeto));
			gerador.addSubRelatorio(new PlanoAcademico(projeto));
			gerador.addSubRelatorio(new CorpoDocentePromotor(projeto.getDocentesPromotora()));
			gerador.addSubRelatorio(new QuantitativoCorpoDocente(projeto.getDocentesPromotora()));
			gerador.addSubRelatorio(new CorpoDocenteReceptor(projeto.getDocentesReceptora()));
			gerador.addSubRelatorio(new QuantitativoCorpoDocente(projeto.getDocentesReceptora()));
			gerador.addSubRelatorio(new DisciplinasProjeto(projeto.getDisciplinas()));
			gerador.addSubRelatorio(new PlanejamentoProjeto(projeto));
			gerador.addSubRelatorio(new InfraestruturaReceptora(projeto.getInfraestrutura(), projeto.isInternacional()));
			gerador.addSubRelatorio(new CronogramaProjeto(projeto));
			
			pdf = gerador.finish();
		} catch (DocumentException e) {
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		
		return new AsyncResult<SucupiraTempFile>(pdf);
	}
	
}
