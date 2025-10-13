package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dao.QuantitativoDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocenteMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.AssociacaoDocenteMinterDinterDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteRelacionamentoCategoriaColetaDao;

/**
 * Handler responsável por extrair as informações dos Docentes para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosDocente extends AbstractExecutorColetaDados {

	@Inject
	DocenteColetaDao docenteDao;

    @Inject
    AssociacaoDocenteMinterDinterDao associacaoDocenteMinterDinterDao;
	
	@Inject
	DadosColetaDao coletaDao;
	
	@Inject
	private QuantitativoDocenteDao quantitativoDao;
	
	@Inject
	private SicaBolsaDao sicaBolsaDao;
	
	@Inject
	private DocenteRelacionamentoCategoriaColetaDao docenteRelacionamentoCategoriaColetaDao;
	
	@Override
	public void executarColetaDados() {

		List<Docente> docentes = docenteDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), 0);
		
		if(isNotEmpty(docentes)){
			
			InformacoesContextoEnvioColeta info = preencherInfo(docentes);
			
			for(Docente docente : docentes){
				
				/* Se não possui identificador registrado, então é descartado */
				if(isEmpty(info.getIdentificadoresPessoa().get(docente.getPessoa()))){
					continue;
				}
				
				AddDocente addDocente = coletarDocente(	docente, 
														info.getIdentificadoresPessoa().get(docente.getPessoa()), 
														info.getAbreviaturasPessoa().get(docente.getPessoa()),
														info.getPessoaSicaBolsa().get(docente.getPessoa()),
														info.getEmailsPessoa().get(docente.getPessoa()));
				
				coletaTituloPessoaDocente(info.getTitulosPessoa().get(docente.getPessoa()), addDocente);
				
				coletaVinculoAtualDocente(info.getVinculosDocente().get(docente.getRelacionamentoPessoa()), addDocente);
				
				coletaQuantitativoDocente(info.getQuantitativoDocente().get(docente.getId()), addDocente);
				
				coletaAfastamentosDocente(info.getAfastamentosDocente().get(docente), addDocente);

				coletaMinterDinterDocente(info.getAssociacoesDocenteMinterDinter().get(docente),addDocente);
				
				List<AddCategoriaDocente> listaAddCategoriaDocente = coletaCategoriaDocente(info.getCategoriasDocente().get(docente), addDocente);
				addDocente.setCategorias(listaAddCategoriaDocente);
				
				getDadosEnvioColeta().getListaAddDocente().add(addDocente);
			}
		}
	}

	/**
	 * Coleta os dados do docente
	 * @param info
	 * @param docente
	 * @return
	 */
	public AddDocente coletarDocente(Docente docente, IdentificadorRegistrado ident, NomeAbnt nomeAbnt, SicaBolsa sicaBolsa, String email) {
		AddDocente addDocente = new AddDocente();
		addDocente.setAddProgramaIes(new AddProgramaIes());
		
		addDocente.setIdDocente(docente.getId());
		addDocente.setIdPessoa(docente.getPessoa().getId());
		addDocente.getAddProgramaIes().setIdIes(docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId());
		
		addDocente.setNome(docente.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa());
		addDocente.setSexo(docente.getRelacionamentoPessoa().getPessoaFisica().getTpGenero());
		addDocente.setDataNascimento(docente.getRelacionamentoPessoa().getPessoaFisica().getDtNascimento());
		addDocente.setIdNacionalidade(docente.getRelacionamentoPessoa().getPessoaFisica().getPais().getId());
		addDocente.setNacionalidade(docente.getRelacionamentoPessoa().getPessoaFisica().getPais().getNmPais());
		addDocente.setNumeroORCid(docente.getPessoaFisica().getNumeroOrcid());
		addDocente.setEmail(email);
		
		addDocente.setIdTipoDocumento(ident.getTipoIdentificadorRegistrado().getId());
		addDocente.setTipoDocumento(ident.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
		addDocente.setNumeroDocumento(ident.getNumeroIdentificadorRegistrado());
		
		if(!ValidatorUtil.isEmpty(ident.getPaisExpedidor())){
			addDocente.setIdPaisDocumento(ident.getPaisExpedidor().getId());
			addDocente.setPaisDocumento(ident.getPaisExpedidor().getNmPais());
		}
		
		if(nomeAbnt != null){
			addDocente.setNomeAbnt(nomeAbnt.getNmAbreviadoAbnt());
		}
		
		if(sicaBolsa != null){
			addDocente.setCategoriaBolsaProdutividade(sicaBolsa.getCategoria());
		}
		
		return addDocente;
	}

	/**
	 * Coleta a titulação do docente
	 * @param titulo
	 * @param addDocente
	 */
	public void coletaTituloPessoaDocente(TituloPessoaFisica titulo, AddDocente addDocente) {
		if(isNotEmpty(titulo)){
			addDocente.setIdGrauAcademico(titulo.getGrauAcademico().getId());
			addDocente.setNmGrauAcademico(titulo.getGrauAcademico().getNome());
			addDocente.setDataInicioTitulacao(titulo.getDataInicioTitulo());
			addDocente.setDataFimTitulacao(titulo.getDataFimTitulo());
			
			if(!isEmpty(titulo.getAreaConhecimento())){
				addDocente.setIdAreaFormacao(titulo.getAreaConhecimento().getId());
				addDocente.setCodigoAreaFormacao(titulo.getAreaConhecimento().getCodigo());
				addDocente.setNomeAreaFormacao(titulo.getAreaConhecimento().getNome());
			}
			
			if(!isEmpty(titulo.getInstituicaoEnsino())){
				addDocente.setIdIesTitulacao(titulo.getInstituicaoEnsino().getId());
				addDocente.setSiglaIesTitulacao(titulo.getInstituicaoEnsino().getSgInstituicaoEnsino());
				addDocente.setNomeIesTitulacao(titulo.getInstituicaoEnsino().getNmPessoa());
				addDocente.setIdPaisIesTitulacao(titulo.getInstituicaoEnsino().getPais().getId());
				addDocente.setPaisIesTitulacao(titulo.getInstituicaoEnsino().getPais().getNmPais());
			}
		}
	}

	/**
	 * Coleta o vínculo atual do docentes
	 * @param vinculo
	 * @param addDocente
	 */
	public void coletaVinculoAtualDocente(VinculoEmprego vinculo, AddDocente addDocente) {
		if(isNotEmpty(vinculo)){
			addDocente.setDataInicioVinculo(vinculo.getDataInicio());
			addDocente.setDataFimVinculo(vinculo.getDataFim());
			
			if(isNotEmpty(vinculo.getTipoVinculo())){
				addDocente.setTipoVinculo(vinculo.getTipoVinculo().toString());
				addDocente.setNomeTipoVinculoIes(vinculo.getDsTipoVinculo());
			}
			
			if(isNotEmpty(vinculo.getTipoRegimeTrabalho())){
				addDocente.setTipoRegimeTrabalho(vinculo.getTipoRegimeTrabalho().toString());
				addDocente.setRegimeTrabalho(vinculo.getDsTipoRegimeTrabalho());
				addDocente.setQtHorasVinculo(vinculo.getCargaHorariaSemanal());
			}
			
		}
	}

	/**
	 * Coleta o quantitativo de orientações do docente
	 * @param d
	 * @param addDocente
	 */
	public void coletaQuantitativoDocente(QuantitativoDocente quantitativo, AddDocente addDocente) {
		addDocente.setCargaHorariaAnualGraduacao(quantitativo.getQtCargaHorariaAnualGrad());
		addDocente.setQtdDisciplinas(quantitativo.getNrDisciplina());
		addDocente.setQtdOrientandoIniciacaoCientifica(quantitativo.getQtOrientandoIniciacaoCientifica());
		addDocente.setQtdOrientandoProjetoFinal(quantitativo.getQtOrientandoProjetoFinal());
		addDocente.setQtdOrientandoTutoria(quantitativo.getQtOrientandoTutoria());
		addDocente.setQtdOrientacaoDoutorado(quantitativo.getQtOrientandoDoutorado());
		addDocente.setQtdOrientacaoMestrado(quantitativo.getQtOrientandoMestrado());
		addDocente.setQtdOrientacaoMestradoProf(quantitativo.getQtOrientandoMestradoProf());
		addDocente.setQtdOrientacaoDoutoradoProf(quantitativo.getQtOrientandoDoutoradoProf());
	}

	/**
	 * Coleta o afastamento do docente
	 * @param d
	 * @param addDocente
	 */
	public void coletaAfastamentoDocente(List<DocenteAfastamento> afastamentos, AddDocente addDocente) {
		if(isNotEmpty(afastamentos)){
			for (DocenteAfastamento docenteAfastamento : afastamentos) {
				AddDocenteAfastamento addDocenteAfastamento = new AddDocenteAfastamento();
				addDocenteAfastamento.setIdMotivoAfastamento(docenteAfastamento.getId());
				addDocenteAfastamento.setDsMotivoAfastamento(docenteAfastamento.getMotivoAfastamento().getDenominacao());
				addDocenteAfastamento.setDtInicioAfastamento(docenteAfastamento.getDataInicioAfastamento());
				addDocenteAfastamento.setDtInicioAfastamento(docenteAfastamento.getDataFimAfastamento());
				addDocenteAfastamento.setIdIesAfastamento(docenteAfastamento.getIesAfastamento().getId());
				addDocenteAfastamento.setNomeIesAfastamento(docenteAfastamento.getIesAfastamento().getDescricao());
				addDocente.getAddDocenteAfastamentos().add(addDocenteAfastamento);
			}
			
		}
	}
	
	/**
	 * Coleta os afastamentos do docente
	 * @param d
	 * @param addDocente
	 */
	public void coletaAfastamentosDocente(List<DocenteAfastamento> afastamentos, AddDocente addDocente) {
		if(isNotEmpty(afastamentos)){
			addDocente.setAddDocenteAfastamentos(new ArrayList<AddDocenteAfastamento>());
			for (DocenteAfastamento docenteAfastamento : afastamentos) {
				AddDocenteAfastamento addDocenteAfastamento = new AddDocenteAfastamento();
				addDocenteAfastamento.setIdMotivoAfastamento(docenteAfastamento.getMotivoAfastamento().getId());
				addDocenteAfastamento.setAddDocente(addDocente);
				addDocenteAfastamento.setDsMotivoAfastamento(docenteAfastamento.getMotivoAfastamento().getDenominacao());
				addDocenteAfastamento.setDtInicioAfastamento(docenteAfastamento.getDataInicioAfastamento());
				addDocenteAfastamento.setDtFimAfastamento(docenteAfastamento.getDataFimAfastamento());
				addDocenteAfastamento.setIdIesAfastamento(docenteAfastamento.getIesAfastamento().getId());
				addDocenteAfastamento.setNomeIesAfastamento(docenteAfastamento.getIesAfastamento().getDescricao());
				if(docenteAfastamento.getDsUsuarioUltimaAlteracao() != null) {
				addDocenteAfastamento.setDsUsuarioUltimaAlteracao(docenteAfastamento.getDsUsuarioUltimaAlteracao());
				}else {
					addDocenteAfastamento.setDsUsuarioUltimaAlteracao("WEBSUCUPIRA");
				}
				addDocente.getAddDocenteAfastamentos().add(addDocenteAfastamento);
				
			}
			
		}
	}


    /**
     * Coleta os projetos minter dinter
     * @param d
     * @param addDocente
     */
    public void coletaMinterDinterDocente(List<AssociacaoDocenteMinterDinter> associacoes, AddDocente addDocente) {
        if(isNotEmpty(associacoes)){
            addDocente.setAddDocenteMinterDinters(new ArrayList<AddDocenteMinterDinter>());
            for(AssociacaoDocenteMinterDinter obj : associacoes) {
                AddDocenteMinterDinter addDocenteMinterDinter = new AddDocenteMinterDinter();
                addDocenteMinterDinter.setAddMinterDinter(new AddMinterDinter());
                addDocenteMinterDinter.getAddMinterDinter().setIdMinterDinter(obj.getProgramaMinterDinter().getId());
                addDocenteMinterDinter.setDataInicio(obj.getDataInicio());
                addDocenteMinterDinter.setDataFim(obj.getDataFim());
                addDocente.getAddDocenteMinterDinters().add(addDocenteMinterDinter);
            }
        }
    }

	/**
	 * Coleta as categorias do docente
	 * @param categorias
	 * @param addDocente
	 */
	public List<AddCategoriaDocente> coletaCategoriaDocente(List<DocenteRelacionamentoCategoria> categorias, AddDocente addDocente) {
		
		List<AddCategoriaDocente> listaAddCategoriaDocente = new ArrayList<>();
		boolean saveDateFim = false;
		
		for(DocenteRelacionamentoCategoria drc : categorias) {
			saveDateFim = drc.getDtFim() != null && CalendarUtil.getAno(drc.getDtFim()) <= getAnoBaseCalendario();
			
			AddCategoriaDocente addCat = new AddCategoriaDocente();
			addCat.setAddDocente(addDocente);
			addCat.setDataFim(saveDateFim ? drc.getDtFim() : null);
			addCat.setDataInicio(drc.getDtInicio());
			addCat.setDenominacao(drc.getCategoriaDocente().getDenominacao());
			addCat.setCargaHorariaSemanal(drc.getCargaHorariaSemanal());
			
			listaAddCategoriaDocente.add(addCat);					
		}
		
		return listaAddCategoriaDocente;
		
	}
	
	/**
	 * Preenche as informações necessárias para a coleta do docente
	 * @param docentes
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInfo(List<Docente> docentes) {
		HashSet<Long> idsPessoa = new HashSet<Long>();
		HashSet<Long> idsDocente = new HashSet<Long>();
		HashSet<Long> idsRelacionamento = new HashSet<Long>();
		
		for(Docente docente : docentes){
			idsDocente.add(docente.getId());
			idsPessoa.add(docente.getPessoa().getId());
			idsRelacionamento.add(docente.getRelacionamentoPessoa().getId());
		}
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		
		info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoa));
		info.setTitulosPessoa(coletaDao.findTituloMaisRecenteByPessoa(idsPessoa, getAnoBaseCalendario()));
		info.setAbreviaturasPessoa(coletaDao.findAbreviaturasByPessoa(idsPessoa));
		info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoa));
		info.setPessoaSicaBolsa(sicaBolsaDao.findByPessoa(idsPessoa));
		info.setVinculosDocente(docenteDao.findVinculoMaisRecenteByRelacionamento(idsRelacionamento, getIdPrograma()));
		//Alteração para setar a lista de afastamentos de docentes.
		info.setAfastamentosDocente(docenteDao.findAfastamentoAtual(idsDocente,getAnoBaseCalendario()));
		info.setCategoriasDocente(docenteRelacionamentoCategoriaColetaDao.findGeral(idsDocente, getAnoBaseCalendario()));
		info.setQuantitativoDocente(preencherQuantitativos(idsDocente, getAnoBaseCalendario()));
		info.setAssociacoesDocenteMinterDinter(associacaoDocenteMinterDinterDao.findUltimasAssociacoesByDocentesAno(idsDocente, getAnoBaseCalendario()));
		
		return info;
	}
	
	/**
	 * Responsável por preencher o quantitativo de orientações do docente
	 * 
	 * @param idsDocente
	 * @param anoBase
	 */
	private Map<Long, QuantitativoDocente> preencherQuantitativos(Collection<Long> idsDocente, int anoBase) {
		
		Map<Long, QuantitativoDocente> quantitativosDocente = docenteDao.findQuantitativosByDocentesCalendario(idsDocente, anoBase);
		Map<Long, QuantitativoDocente> mapa = quantitativoDao.findOrientacoesByDocentesAno(idsDocente, anoBase);
		
		for(Long idDocente : idsDocente){
			
			if(!quantitativosDocente.containsKey(idDocente))
				quantitativosDocente.put(idDocente, new QuantitativoDocente());
				
			if(!mapa.isEmpty() && mapa.containsKey(idDocente)){
				QuantitativoDocente quant = mapa.get(idDocente);
				quantitativosDocente.get(idDocente).setQtOrientandoDoutorado(quant.getQtOrientandoDoutorado());
				quantitativosDocente.get(idDocente).setQtOrientandoMestrado(quant.getQtOrientandoMestrado());
				quantitativosDocente.get(idDocente).setQtOrientandoMestradoProf(quant.getQtOrientandoMestradoProf());
				quantitativosDocente.get(idDocente).setQtOrientandoDoutoradoProf(quant.getQtOrientandoDoutoradoProf());
			} else {
				quantitativosDocente.get(idDocente).setQtOrientandoDoutorado(0);
				quantitativosDocente.get(idDocente).setQtOrientandoMestrado(0);
				quantitativosDocente.get(idDocente).setQtOrientandoMestradoProf(0);
				quantitativosDocente.get(idDocente).setQtOrientandoDoutoradoProf(0);
			}
		}
		
		return quantitativosDocente;
	}

}
