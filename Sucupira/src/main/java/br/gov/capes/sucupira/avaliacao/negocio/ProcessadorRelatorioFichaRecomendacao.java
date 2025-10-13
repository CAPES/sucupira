package br.gov.capes.sucupira.avaliacao.negocio;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sucupira.avaliacao.dao.ClientelaVisitaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ClientelaVisita;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.relatorio.RelatorioFichaRecomendacao;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Entidade responsável por realizar as validações de regra de negócio recomendação
 * de relatório de ficha
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioFichaRecomendacao extends ProcessadorSucupira{

	@Inject
	private FichaAvaliacaoHelper helper;

	/**
	 * Responsável pela geração de relatório de ficha de recomendação
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws Exception
	 */
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(AbstractFichaAvaliacao obj, boolean publico, String usuarioRequisicao) throws Exception{

		obj = helper.carregaDadosFichaAreaAvaliacao(obj);
		helper.carregarDadosComplementares(obj.getPreenchimentoFicha(), publico);

		if(obj instanceof FichaAvaliacaoMinterDinter)
			((FichaAvaliacaoMinterDinter) obj).setDiligencias(getDao(DiligenciaPciDao.class).findDiligenciasProjeto(((FichaAvaliacaoMinterDinter) obj).getProposta().getId()));

		if (obj.getPreenchimentoFicha().getId() != 0){

			carregaComissaoAvaliacao(obj);
			carregaDadosDiligencia(obj,publico);
		}

		RelatorioFichaRecomendacao relatorio = new RelatorioFichaRecomendacao();
		SucupiraTempFile entrada = relatorio.gerar(obj,usuarioRequisicao);
		SucupiraTempFile saida = SucupiraPdfReportIText.adicionaMarcaDagua(entrada, usuarioRequisicao, obj.isAvaliacaoPrograma() ? true : false);
		
		return new AsyncResult<SucupiraTempFile>(saida);
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioProponenteProReitor(AbstractFichaAvaliacao obj, boolean publico, String usuarioRequisicao) throws Exception{

		obj = helper.carregaDadosFichaAreaAvaliacao(obj);
		helper.carregarDadosComplementares(obj.getPreenchimentoFicha(), publico);

		if (obj.getPreenchimentoFicha().getId() != 0){

			carregaComissaoAvaliacao(obj);
			carregaDadosDiligencia(obj,publico);
		}

		obj.getPreenchimentoFicha().setNota(0);
		obj.getPreenchimentoFicha().setNotaDoutorado(0);

		SucupiraTempFile entrada = new RelatorioFichaRecomendacao().gerar(obj,usuarioRequisicao);
		SucupiraTempFile saida = SucupiraPdfReportIText.adicionaMarcaDagua(entrada, usuarioRequisicao, obj.isAvaliacaoPrograma() ? true : false);

		return new AsyncResult<SucupiraTempFile>(saida);		
	}

	private void carregaComissaoAvaliacao(AbstractFichaAvaliacao obj) {
		if (obj.isAvaliacaoCursosNovos()){
			obj.getPreenchimentoFicha().setComissaoAvaliacao(getDao(ContextoRelacionamentoDao.class)
					.findConsultoresAvaliacaoAPCN(obj.getPreenchimentoFicha().getId()));
		} else if (obj.isAvaliacaoPrograma()) {
			obj.getPreenchimentoFicha().setComissaoAvaliacao(getDao(ContextoRelacionamentoDao.class)
					.findConsultoresAvaliacaoPrograma(obj.getPreenchimentoFicha().getId()));
		} else if (obj.isAvaliacaoMinterDinter()) {
			obj.getPreenchimentoFicha().setComissaoAvaliacao(getDao(ContextoRelacionamentoDao.class)
					.findConsultoresAvaliacaoMinterDinter(obj.getPreenchimentoFicha().getId()));
		}
	}

	private void carregaComissaoReconsideracao(AbstractFichaAvaliacao obj) {
		if (obj.isAvaliacaoCursosNovos()){
			obj.getPreenchimentoFicha().getReconsideracao().setComissaoReconsideracao(getDao(ContextoRelacionamentoDao.class)
					.findConsultoresReconsideracaoAPCN(obj.getPreenchimentoFicha().getId()));
		} else if (obj.isAvaliacaoPrograma()) {
			obj.getPreenchimentoFicha().getReconsideracao().setComissaoReconsideracao(getDao(ContextoRelacionamentoDao.class)
					.findConsultoresReconsideracaoPrograma(obj.getPreenchimentoFicha().getId()));
		} else if (obj.isAvaliacaoMinterDinter()) {
			obj.getPreenchimentoFicha().getReconsideracao().setComissaoReconsideracao(getDao(ContextoRelacionamentoDao.class)
					.findConsultoresReconsideracaoMinterDinter(obj.getPreenchimentoFicha().getId()));
		}
	}

	private void carregaDadosDiligencia(AbstractFichaAvaliacao obj, boolean publico) throws DAOException {

		obj.getPreenchimentoFicha().setDiligenciasAvaliacao(getDao(DiligenciaPropostaDao.class).
				findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), null, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, 
						publico ? TipoSituacaoSubDiligencia.getSituacoesDisponivelCoordenadorPPG() : null));

		obj.getPreenchimentoFicha().getDiligenciasAvaliacao().addAll(getDao(DiligenciaPropostaDao.class).
				findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), null, TipoEtapa.AVALIACAO, SubtipoEtapa.RECONSIDERACAO, 
						publico ? TipoSituacaoSubDiligencia.getSituacoesDisponivelCoordenadorPPG() : null));

		obj.getPreenchimentoFicha().setDiligenciasCTC(getDao(DiligenciaPropostaDao.class).
				findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), null, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE, 
						publico ? TipoSituacaoSubDiligencia.getSituacoesDisponivelCoordenadorPPG() : null));

		obj.getPreenchimentoFicha().getDiligenciasCTC().addAll(getDao(DiligenciaPropostaDao.class).
				findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), null, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO, 
						publico ? TipoSituacaoSubDiligencia.getSituacoesDisponivelCoordenadorPPG() : null));

		List<ClientelaVisita> clientelasVisita = getDao(ClientelaVisitaDao.class).findClientelaVisitaByFicha(obj.getPreenchimentoFicha().getId());
		Map<Long, List<RelacionamentoPessoa>> comissaoVisita = new HashMap<Long, List<RelacionamentoPessoa>>();
		Map<Long, Map<Character, CoordenacaoArea>> coordenadoresVisita = new HashMap<>();
		if (!clientelasVisita.isEmpty()){
			List<Long> idsEventos = new ArrayList<Long>();
			for (ClientelaVisita c : clientelasVisita)
				idsEventos.add(c.getIdEventoSAE());

			coordenadoresVisita = getDao(ClientelaVisitaDao.class).findCoordenadorAreaByClientelaVisita(SucupiraUtil.getIdsObjetos(clientelasVisita));

			Map<Long, List<PessoaFisica>> comissaoVisitaSAE = getDao(ConsultasSAEDao.class).findConsultoresByEventos(idsEventos);

			for (Entry<Long, List<PessoaFisica>> e : comissaoVisitaSAE.entrySet())
				comissaoVisita.put(e.getKey(), getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(e.getValue()), TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA));

		}

		Map<Long, List<ContextoRelacionamento>> comissao = getDao(ContextoRelacionamentoDao.class).findConsultoresDiligenciaByFicha(obj.getPreenchimentoFicha().getId(),TipoEtapa.AVALIACAO);
		for (AbstractDiligencia diligencia : obj.getPreenchimentoFicha().getDiligenciasAvaliacao()){

			if (comissao.containsKey(diligencia.getDiligencia().getId()))
				diligencia.setComissaoSolicitante(comissao.get(diligencia.getDiligencia().getId()));

			for (SubDiligencia sub : diligencia.getSubDiligencias()){

				if (sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCoordArea())
					sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
				else
					sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));

				if (sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
					for (ClientelaVisita c : clientelasVisita){

						if (ValidatorUtil.isNotEmpty(coordenadoresVisita) && coordenadoresVisita.containsKey(c.getId()))
							c.setCoordenadores(coordenadoresVisita.get(c.getId()));

						if (comissaoVisita.containsKey(c.getIdEventoSAE()))
							c.setConsultores(comissaoVisita.get(c.getIdEventoSAE()));

						if (c.getSubDiligencia().equals(sub))
							sub.setClientelaVisita(c);

					}
				}
			}
		}

		for (AbstractDiligencia diligencia : obj.getPreenchimentoFicha().getDiligenciasCTC()){
			for (SubDiligencia sub : diligencia.getSubDiligencias()){
				if (sub.getTipoSubDiligencia().isSubDiligenciaComissao())
					sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
				else {
					if (sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCoordArea())
						sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
					else
						sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
				}
			}
		}
	}

	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioReconsideracao(AbstractFichaAvaliacao obj, boolean publico, String usuarioRequisicao) throws Exception {

		obj = helper.carregaDadosFichaAreaAvaliacao(obj);
		helper.carregarDadosComplementares(obj.getPreenchimentoFicha(),publico);

		if (obj.getPreenchimentoFicha().getId() != 0){

			carregaComissaoAvaliacao(obj);

			carregaComissaoReconsideracao(obj);

			carregaDadosDiligencia(obj, publico);
		}

		SucupiraTempFile entrada = new RelatorioFichaRecomendacao().gerarReconsideracao(obj,usuarioRequisicao);
		SucupiraTempFile saida = SucupiraPdfReportIText.adicionaMarcaDagua(entrada, usuarioRequisicao, obj.isAvaliacaoPrograma() ? true : false);

		return new AsyncResult<SucupiraTempFile>(saida);
	}

	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioReconsideracaoProponenteProReitor(AbstractFichaAvaliacao obj, boolean publico, String usuarioRequisicao) throws Exception {

		obj = helper.carregaDadosFichaAreaAvaliacao(obj);
		helper.carregarDadosComplementares(obj.getPreenchimentoFicha(),publico);

		if (obj.getPreenchimentoFicha().getId() != 0){

			carregaComissaoAvaliacao(obj);

			carregaComissaoReconsideracao(obj);

			carregaDadosDiligencia(obj, publico);
		}

		obj.getPreenchimentoFicha().setNota(0);
		obj.getPreenchimentoFicha().setNotaDoutorado(0);
		obj.getPreenchimentoFicha().getReconsideracao().setNotaMestrado(0);
		obj.getPreenchimentoFicha().getReconsideracao().setNotaDoutorado(0);

		SucupiraTempFile entrada = new RelatorioFichaRecomendacao().gerarReconsideracao(obj,usuarioRequisicao);
		SucupiraTempFile saida = SucupiraPdfReportIText.adicionaMarcaDagua(entrada, usuarioRequisicao, obj.isAvaliacaoPrograma() ? true : false);

		return new AsyncResult<SucupiraTempFile>(saida);
	}

	@Asynchronous
	public Future<Map<String,Object>> gerarRelatorioFichaObjeto(AbstractFichaAvaliacao obj, boolean publico) throws Exception{

		obj = helper.carregaDadosFichaAreaAvaliacao(obj);
		helper.carregarDadosComplementares(obj.getPreenchimentoFicha(), publico);

		boolean possuiReconsideracao = helper.isEmReconsideracao(obj);
		if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha())){
			carregaComissaoAvaliacao(obj);
			carregaDadosDiligencia(obj, publico);

			if (possuiReconsideracao){
				carregaComissaoReconsideracao(obj);
			}
		}

		obj.getPreenchimentoFicha().setPublico(publico);
		obj.getPreenchimentoFicha().setCoordenadorArea(false);

		RelatorioFichaRecomendacao relatorio = new RelatorioFichaRecomendacao();
		Map<String,Object> entrada = null;
		
		if (!possuiReconsideracao)
			entrada = relatorio.gerarObject(obj);
		else
			entrada = relatorio.gerarReconsideracaoObject(obj);

		return new AsyncResult<>(entrada);
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioFicha(AbstractFichaAvaliacao obj, boolean publico, String usuarioRequisicao, Boolean isCoordenadorArea) throws Exception {

		obj = helper.carregaDadosFichaAreaAvaliacao(obj);
		helper.carregarDadosComplementares(obj.getPreenchimentoFicha(), publico);

		boolean possuiReconsideracao = helper.isEmReconsideracao(obj);
		if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha())){
			carregaComissaoAvaliacao(obj);
			carregaDadosDiligencia(obj, publico);

			if (possuiReconsideracao){
				carregaComissaoReconsideracao(obj);
			}
		}

		obj.getPreenchimentoFicha().setPublico(publico);
		obj.getPreenchimentoFicha().setCoordenadorArea(isCoordenadorArea);

		SucupiraTempFile entrada = null;
		if (!possuiReconsideracao)
			entrada = new RelatorioFichaRecomendacao().gerar(obj,usuarioRequisicao);
		else
			entrada = new RelatorioFichaRecomendacao().gerarReconsideracao(obj,usuarioRequisicao);

		SucupiraTempFile saida = SucupiraPdfReportIText.adicionaMarcaDagua(entrada, usuarioRequisicao, obj.isAvaliacaoPrograma() ? true : false);
		return new AsyncResult<SucupiraTempFile>(saida);

	}

	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioFichaLote(List<AbstractFichaAvaliacao> fichas, String usuarioRequisicao) throws Exception{

		SucupiraTempFile retorno = new SucupiraTempFile();

		byte[] buffer = new byte[1024];

		try {
			List<AbstractFichaAvaliacao> fichasRelatorio = helper.carregaDadosFichasAreaAvaliacao(fichas);

			Map<String,Integer> mapaArquivosGerados = new HashMap<>();

			Map<AbstractFichaAvaliacao, Boolean> isEmReconsideracao = new HashMap<>();
			if (!fichasRelatorio.isEmpty()) {
				helper.carregaDadosComplementares(fichasRelatorio);
				carregaComissaoAvaliacao(fichasRelatorio);
				carregaComissaoReconsideracao(fichasRelatorio);
				isEmReconsideracao = helper.isEmReconsideracao(fichasRelatorio);
			}

			FileOutputStream fos = new FileOutputStream(retorno);
			try(ZipOutputStream zos = new ZipOutputStream(fos)){
				for (AbstractFichaAvaliacao ficha : fichasRelatorio){

					String nomeArquivo = "relatorio";
					if (ficha instanceof FichaAvaliacaoProposta){
						nomeArquivo += "_"+((FichaAvaliacaoProposta) ficha).getProposta().getNumero()+"_"+((FichaAvaliacaoProposta) ficha).getProposta().getAno();
					} else if (ficha instanceof FichaAvaliacaoMinterDinter){
						nomeArquivo += "_"+((FichaAvaliacaoMinterDinter) ficha).getProposta().getNumeroProposta()+"_"+((FichaAvaliacaoMinterDinter) ficha).getProposta().getAnoProposta();
					} else if (ficha instanceof FichaAvaliacaoPrograma){
						nomeArquivo += "_"+((FichaAvaliacaoPrograma) ficha).getPrograma().getCodigo();
					}

					if (mapaArquivosGerados.containsKey(nomeArquivo)){
						mapaArquivosGerados.put(nomeArquivo, mapaArquivosGerados.get(nomeArquivo)+1);
						nomeArquivo += "_("+mapaArquivosGerados.get(nomeArquivo)+")";
					} else {
						mapaArquivosGerados.put(nomeArquivo, 1);
					}

					SucupiraTempFile relatorio = null;
					if (isEmReconsideracao.get(ficha)){
						relatorio = new RelatorioFichaRecomendacao().gerarReconsideracao(ficha,usuarioRequisicao);
					} else {
						relatorio = new RelatorioFichaRecomendacao().gerar(ficha,usuarioRequisicao);
					}

					ZipEntry ze= new ZipEntry(nomeArquivo+".pdf");
					zos.putNextEntry(ze);

					SucupiraTempFile relatorioComMarca = SucupiraPdfReportIText.adicionaMarcaDagua(relatorio, usuarioRequisicao, ficha.isAvaliacaoPrograma() ? true : false);
					try(FileInputStream in = new FileInputStream(relatorioComMarca)){

						int len;
						while ((len = in.read(buffer)) > 0) {
							zos.write(buffer, 0, len);
						}
					}
					relatorio.delete();
					relatorioComMarca.delete();
				}
				zos.closeEntry();
				zos.finish();
			}
		} catch (Exception e) {
			throw e;
		} 

		return new AsyncResult<SucupiraTempFile>(retorno);

	}

	private void carregaComissaoAvaliacao(List<AbstractFichaAvaliacao> obj) {

		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> mapaConsultoresAPCN = getDao(ContextoRelacionamentoDao.class)
				.findConsultoresAvaliacaoAPCN(SucupiraUtil.getIdsObjetos(obj, "preenchimentoFicha.id"));
		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> mapaConsultoresMD = getDao(ContextoRelacionamentoDao.class)
				.findConsultoresAvaliacaoMinterDinter(SucupiraUtil.getIdsObjetos(obj, "preenchimentoFicha.id"));
		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> mapaConsultoresPrograma = getDao(ContextoRelacionamentoDao.class)
				.findConsultoresAvaliacaoPrograma(SucupiraUtil.getIdsObjetos(obj, "preenchimentoFicha.id"));

		for (AbstractFichaAvaliacao abst : obj){
			if (abst instanceof FichaAvaliacaoProposta){
				abst.getPreenchimentoFicha().setComissaoAvaliacao(mapaConsultoresAPCN.get(abst.getPreenchimentoFicha()));
			} else if (abst instanceof FichaAvaliacaoMinterDinter){
				abst.getPreenchimentoFicha().setComissaoAvaliacao(mapaConsultoresMD.get(abst.getPreenchimentoFicha()));
			} else if (abst instanceof FichaAvaliacaoPrograma){
				abst.getPreenchimentoFicha().setComissaoAvaliacao(mapaConsultoresPrograma.get(abst.getPreenchimentoFicha()));
			}
		}
	}

	private void carregaComissaoReconsideracao(List<AbstractFichaAvaliacao> obj) {
		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> mapaConsultoresAPCN = getDao(ContextoRelacionamentoDao.class)
				.findConsultoresReconsideracaoAPCN(SucupiraUtil.getIdsObjetos(obj, "preenchimentoFicha.id"));
		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> mapaConsultoresMD = getDao(ContextoRelacionamentoDao.class)
				.findConsultoresReconsideracaoMinterDinter(SucupiraUtil.getIdsObjetos(obj, "preenchimentoFicha.id"));
		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> mapaConsultoresPrograma = getDao(ContextoRelacionamentoDao.class)
				.findConsultoresReconsideracaoPrograma(SucupiraUtil.getIdsObjetos(obj, "preenchimentoFicha.id"));

		for (AbstractFichaAvaliacao abst : obj){
			if (ValidatorUtil.isNotEmpty(abst.getPreenchimentoFicha().getReconsideracao())){
				if (abst instanceof FichaAvaliacaoProposta){
					abst.getPreenchimentoFicha().getReconsideracao().setComissaoReconsideracao(mapaConsultoresAPCN.get(abst.getPreenchimentoFicha()));
				} else if (abst instanceof FichaAvaliacaoMinterDinter){
					abst.getPreenchimentoFicha().getReconsideracao().setComissaoReconsideracao(mapaConsultoresMD.get(abst.getPreenchimentoFicha()));
				} else if (abst instanceof FichaAvaliacaoPrograma){
					abst.getPreenchimentoFicha().getReconsideracao().setComissaoReconsideracao(mapaConsultoresPrograma.get(abst.getPreenchimentoFicha()));
				}
			}
		}
	}

}