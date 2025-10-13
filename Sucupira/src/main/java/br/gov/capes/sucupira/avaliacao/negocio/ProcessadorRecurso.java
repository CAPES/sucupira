package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoDocumentoDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.mensagem.MensagemNegocioRecurso;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;
/**
 * Responsável por concentrar as regras de negócio e as operações sobre {@link Recurso} e suas especialidades.
 * @author taekob
 *
 */

@Stateless
public class ProcessadorRecurso extends ProcessadorSucupira {

	@Inject
	private RecursoDao recursoDao;
	
	@Inject
	private FichaAvaliacaoProgramaDao fichaAvaliacaoProgramaDao;
	
	@Inject
	private AvaliacaoProgramaDao avaliacaoProgramaDao;
	
	@Inject
	private SituacaoAvaliacaoProgramaDao situacaoAvaliacaoProgramaDao;
	
	@Inject
	private PropostaSituacaoDao propostaSituacaoDao;
	
	@Inject
	private ReconsideracaoDao reconsideracaoDao;
	
	@Inject
	private RecursoAvaliacaoPropostaDao recursoAvaliacaoPropostaDao;
	
	@Inject
	private RecursoAvaliacaoProgramaDao recursoAvaliacaoProgramaDao;
	
	@Inject
	private RecursoDocumentoDao recursoDocumentoDao;
	
	@Inject
	private EnvioArquivoService servicoDocumento;
	
	public void cadastra(Recurso recurso) throws NegocioException, DAOException{
		validaCadastro(recurso);
		
		if (recurso.getId() == 0){
			int anoAtual = CalendarUtil.getAnoAtual();
			long numRecurso = recursoDao.findMaxNumeroSolicitacaoRecursoByAno(CalendarUtil.getAnoAtual())+1;
			
			recurso.setNumero(numRecurso);
			recurso.setAno(anoAtual);
		}
		
		recurso.setStatusRecurso(StatusRecurso.INCONSISTENTE);
		save(recurso);
		
		gerenciaDocumentos(recurso);
		
	}
	
	public void concluiCadastro(Recurso recurso) throws NegocioException, DAOException{
		validaConclui(recurso);
		
		recurso.setStatusRecurso(StatusRecurso.CONSISTENTE);
		save(recurso);
	}

	public void remove(Recurso recurso) throws NegocioException{
		
		if (recurso == null)
			throw new NegocioException("Dados do recurso não informados.");
		
		if (recurso instanceof RecursoAvaliacaoPrograma){
			RecursoAvaliacaoPrograma recursoBD = recursoAvaliacaoProgramaDao.findById(recurso.getId());
			
			if(ValidatorUtil.isEmpty(recursoBD))
				throw new NegocioException("Dados do recurso não informados.");
			
			if(recursoBD.isPublicado())
				throw new NegocioException(MensagemNegocioRecurso.MSG024.getMsg());
			
			recursoAvaliacaoProgramaDao.delete(recursoBD);
		} else if (recurso instanceof RecursoAvaliacaoProposta){
			RecursoAvaliacaoProposta recursoBD = recursoAvaliacaoPropostaDao.findById(recurso.getId());
			
			if(ValidatorUtil.isEmpty(recursoBD))
				throw new NegocioException("Dados do recurso não informados.");
			
			if(recursoBD.isPublicado())
				throw new NegocioException(MensagemNegocioRecurso.MSG024.getMsg());
			
			recursoAvaliacaoPropostaDao.delete(recursoBD);
		} else {
			throw new NegocioException("Dados do recurso não informados.");
		}
		
		try {
			List<RecursoDocumento> documentos = recursoDocumentoDao.findByRecurso(recurso.getId());
			if (!documentos.isEmpty())
				super.remove(documentos);
			
			recursoDao.delete(recurso);
		} catch (DAOException e) {
			throw new NegocioException("Ocorreu um erro ao remover o recurso "+recurso.getNumeroAno()+". Tente Novamente.",e);
		}
	}
	
	public void publicar(List<Recurso> recursos, Date dataPublicacao) throws NegocioException{
		validaPublicacao(recursos, dataPublicacao);
		for (Recurso r : recursos){
			try {
				recursoDao.update(r, 
						new String[]{"ST_RECURSO","DT_PUBLICACAO","DS_USUARIO_ULTIMA_ALTERACAO","DH_ULTIMA_ALTERACAO"}, 
						new Object[]{StatusRecurso.PUBLICADO.name(),dataPublicacao,getUsuarioLogado().getLogin(),new Date()});
			} catch (DAOException e) {
				e.printStackTrace();
				throw new NegocioException("Ocorreu um erro ao publicar o resultado do recurso "+r.getNumeroAno()+".", e);
			}
		}
	}
	
	private void gerenciaDocumentos(Recurso recurso) throws DAOException {
		if (ValidatorUtil.isNotEmpty(recurso.getDocumentos())){
			for (RecursoDocumento rd : recurso.getDocumentos()) {
				if (rd.getId() == 0) {
					long idArquivo = servicoDocumento.inserirArquivo(rd.getArquivo(), getUsuarioLogado().getId(), getUsuarioLogado().getLogin(), TipoDocumento.OFICIO_SOLICITACAO_REVISAO_NOTA);
					rd.getArquivo().setId(idArquivo);
					rd.setRecurso(recurso);
					rd.setIdDocumento(idArquivo);
					
					save(rd);
				}
			}
		}
		
		List<RecursoDocumento> documentosBD = recursoDocumentoDao.findByRecurso(recurso.getId());
		for (RecursoDocumento rdBanco : documentosBD) {
			if (ValidatorUtil.isEmpty(recurso.getDocumentos()) || !recurso.getDocumentos().contains(rdBanco))
				remove(rdBanco);
		}
	}
	
	private void validaConclui(Recurso recurso) throws NegocioException {
		validaCadastro(recurso);
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		boolean documentoPortalPublico = false;
		List<RecursoDocumento> documentosBD = recursoDocumentoDao.findByRecurso(recurso.getId());
		if (ValidatorUtil.isEmpty(documentosBD)){
			erros.addErro(MensagemNegocioRecurso.MSG017.getMsg());
		} else {
			for (RecursoDocumento rd : documentosBD) {
				if (rd.getExibirPortalPublico() == true) {
					documentoPortalPublico = true;
					break;
				}
			}
			if (!documentoPortalPublico)
				erros.addErro(MensagemNegocioRecurso.MSG017.getMsg());
		}
		
		if (ValidatorUtil.isEmpty(recurso.getParecerComissaoRecurso()) || ValidatorUtil.isEmpty(recurso.getParecerFinalMerito()))
			erros.addErro(MensagemNegocioRecurso.MSG018.getMsg());
		
		Reconsideracao reconsideracao = reconsideracaoDao.findByPreenchimentoFicha(recurso.getPreenchimentoFicha().getId());
		
		if (recurso instanceof RecursoAvaliacaoPrograma){
			RecursoAvaliacaoPrograma recursoPrograma = (RecursoAvaliacaoPrograma) recurso;
			FichaAvaliacaoPrograma fichaPrograma = fichaAvaliacaoProgramaDao.findById(recursoPrograma.getFichaPrograma().getId());
			
			if (ValidatorUtil.isNotEmpty(reconsideracao) && recursoPrograma.isAlteraNota() 
					&& recursoPrograma.getNotaRecurso() == reconsideracao.getNotaMestradoCtc() 
					&& recursoPrograma.isDescredenciaDoutorado() == fichaPrograma.isDesmembramentoCursoReconsideracaoCtc()){
				erros.addErro(MensagemNegocioRecurso.MSG013.getMsg());
			}
		} else if (recurso instanceof RecursoAvaliacaoProposta){
			RecursoAvaliacaoProposta recursoProposta = (RecursoAvaliacaoProposta) recurso;
			
			if (ValidatorUtil.isNotEmpty(reconsideracao) && (recursoProposta.isAlteraNotaMestrado() && recursoProposta.getNotaMestradoRecurso() == reconsideracao.getNotaMestradoCtc())
					|| ValidatorUtil.isNotEmpty(reconsideracao) && (recursoProposta.isAlteraNotaDoutorado() && recursoProposta.getNotaDoutoradoRecurso() == reconsideracao.getNotaDoutoradoCtc())){
				erros.addErro(MensagemNegocioRecurso.MSG022.getMsg());
			}
		} else 
			throw new NegocioException("A funcionalidade de recurso não está disponível para avaliação diferente de programa e cursos novos.");
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validaCadastro(Recurso recurso) throws NegocioException{
		
		if (recurso == null)
			throw new NegocioException("Dados do recurso não informados.");
		
		if (ValidatorUtil.isEmpty(recurso.getTipoAvaliacao())
				|| ValidatorUtil.isEmpty(recurso.getPeriodoAvaliacao())
				|| ValidatorUtil.isEmpty(recurso.getNumeroProcessoSei())
				|| ValidatorUtil.isEmpty(recurso.getDataRecurso())){
			throw new NegocioException("Dados obrigatórios do recurso não foram informados.");
		}
		
		if (recurso instanceof RecursoAvaliacaoPrograma)
			validaRecursoAvaliacaoPrograma(recurso);
		else if (recurso instanceof RecursoAvaliacaoProposta) 
			validaRecursoAvaliacaoProposta(recurso);
		else 
			throw new NegocioException("A funcionalidade de recurso não está disponível para avaliação diferente de programa e cursos novos.");
		
		if (ValidatorUtil.isNotEmpty(recurso.getDocumentos()))
			validaDocumentoAnexo(recurso.getDocumentos());
	}

	private void validaDocumentoAnexo(List<RecursoDocumento> documentosRecurso) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (RecursoDocumento rd : documentosRecurso){
			if (rd.getArquivo().getTamanho() > RecursoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				erros.addErro(MensagemNegocioRecurso.MSG011.getMsg());
			
			if (!RecursoDocumento.EXTENSOES_COMPATIVEIS.contains(rd.getArquivo().getExtensao()))
				erros.addErro(MensagemNegocioRecurso.MSG010.getMsg());
		}
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validaRecursoAvaliacaoProposta(Recurso recurso) throws NegocioException {
		FichaAvaliacaoProposta fichaProposta = ((RecursoAvaliacaoProposta) recurso).getFichaProposta();
		
		if (ValidatorUtil.isEmpty(fichaProposta))
			throw new NegocioException(MensagemNegocioRecurso.MSG021.getMsg());
		
		RecursoAvaliacaoProposta recursoBD = recursoAvaliacaoPropostaDao.findByPeriodoProposta(recurso.getPeriodoAvaliacao().getId(), 
				fichaProposta.getProposta().getId());
		
		if (ValidatorUtil.isNotEmpty(recursoBD)) {
			if(!recurso.equals(recursoBD))
				throw new NegocioException(MensagemNegocioRecurso.MSG012.getMsg());
			else if (recursoBD.isPublicado())
					throw new NegocioException(MensagemNegocioRecurso.MSG023.getMsg());
		}
		
//		Reconsideracao reconsideracao = reconsideracaoDao.findByPreenchimentoFicha(fichaProposta.getPreenchimentoFicha().getId());
//		
//		if (ValidatorUtil.isEmpty(reconsideracao))
//			throw new NegocioException(MensagemNegocioRecurso.MSG020.getMsg());
		
		PropostaSituacao situacao = propostaSituacaoDao.findSituacaoAtualPropostaPrograma(fichaProposta.getProposta().getId());
		if (ValidatorUtil.isEmpty(situacao)){
			throw new NegocioException("Não foi possível recuperar alguns dados da proposta de curso novo selecionado.");
		} else if (!situacao.getTipo().isResultadoPublicadoReconsideracao() && !situacao.getTipo().isResultadoPublicadoAnalise()){
			throw new NegocioException(MensagemNegocioRecurso.MSG020.getMsg());
		}
	}

	private void validaRecursoAvaliacaoPrograma(Recurso recurso) throws NegocioException {
		FichaAvaliacaoPrograma fichaPrograma = ((RecursoAvaliacaoPrograma) recurso).getFichaPrograma();
		
		if (ValidatorUtil.isEmpty(fichaPrograma))
			throw new NegocioException(MensagemNegocioRecurso.MSG007.getMsg());
		
		RecursoAvaliacaoPrograma recursoBD = recursoAvaliacaoProgramaDao.findByPeriodoPrograma(recurso.getPeriodoAvaliacao().getId(), 
				fichaPrograma.getPrograma().getId());
		
		if (ValidatorUtil.isNotEmpty(recursoBD)){ 
			if (!recurso.equals(recursoBD))
				throw new NegocioException(MensagemNegocioRecurso.MSG008.getMsg());
			else if (recursoBD.isPublicado())
				throw new NegocioException(MensagemNegocioRecurso.MSG023.getMsg());
		}
		
//		Reconsideracao reconsideracao = reconsideracaoDao.findByPreenchimentoFicha(fichaPrograma.getPreenchimentoFicha().getId());
//		
//		if (ValidatorUtil.isEmpty(reconsideracao))
//			throw new NegocioException(MensagemNegocioRecurso.MSG006.getMsg());
		
		AvaliacaoPrograma avaliacao = avaliacaoProgramaDao.findByProgramaPeriodo(fichaPrograma.getPrograma().getId(), 
				recurso.getPeriodoAvaliacao().getId());
		if (ValidatorUtil.isEmpty(avaliacao)){
			throw new NegocioException("Não foi possível recuperar a avaliação do programa selecionado.");
		}
		
		SituacaoAvaliacaoPrograma situacao = situacaoAvaliacaoProgramaDao.findAtualByAvaliacaoPrograma(avaliacao.getId());
		if (ValidatorUtil.isEmpty(situacao)){
			throw new NegocioException("Não foi possível recuperar alguns dados da avaliação do programa selecionado.");
		} else if (!situacao.getTipo().isResultadoPublicadoReconsideracao() && !situacao.getTipo().isResultadoPublicadoAnalise()){
			throw new NegocioException(MensagemNegocioRecurso.MSG006.getMsg());
		}
	}

	private void validaPublicacao(List<Recurso> recursos, Date dataPublicacao) throws NegocioException{
		if (ValidatorUtil.isEmpty(recursos))
			throw new NegocioException(MensagemNegocioRecurso.MSG026.getMsg());
		
		if (ValidatorUtil.isEmpty(dataPublicacao))
			throw new NegocioException(MensagemNegocioRecurso.MSG027.getMsg());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		List<Long> idsRecurso = new ArrayList<>();
		for (Recurso r : recursos){
			idsRecurso.add(r.getId());
		}
		
		List<Recurso> recursoDB = recursoDao.findById(idsRecurso);
		for (Recurso r : recursoDB){
			if (!r.isConsistente()){
				if (r.isPublicado())
					erros.addErro(MensagemNegocioRecurso.MSG029.getMsg(), r.getNumeroAno(), CalendarUtil.formatDate(r.getDataPublicacao()));
				else
					erros.addErro(MensagemNegocioRecurso.MSG028.getMsg(), r.getNumeroAno());
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
	}
	
}
