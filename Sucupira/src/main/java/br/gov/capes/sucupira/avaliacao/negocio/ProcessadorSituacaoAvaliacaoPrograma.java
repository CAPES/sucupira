package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;
/**
 * Responsável por concentrar as regras de validação e a persistencia da entidade {@link SituacaoAvaliacaoPrograma}
 * 
 * @author taekob
 *
 */
@Stateless
public class ProcessadorSituacaoAvaliacaoPrograma extends ProcessadorSucupira {

	@Inject
	private SituacaoAvaliacaoProgramaDao dao;
	
	@Inject
	private AvaliacaoProgramaDao daoAvaliacao;
	
	/**
	 * Atualiza a situação da avaliação do programa para o tipo de situação informado
	 * 
	 * @param avaliacaoPrograma
	 * @param tipoSituacao
	 * @param textoJustificativa
	 * @throws NegocioException 
	 */
	public void atualizarSituacao(AvaliacaoPrograma avaliacaoPrograma, TipoSituacaoAvaliacaoPrograma tipoSituacao, String textoJustificativa) throws NegocioException  {
		
		validateAtualizacao(avaliacaoPrograma,tipoSituacao);
		
		AvaliacaoPrograma avalPrograma = daoAvaliacao.findById(avaliacaoPrograma.getId());
		SituacaoAvaliacaoPrograma situacaoAnterior = avalPrograma.getSituacao();
		
		SituacaoAvaliacaoPrograma situacao = new SituacaoAvaliacaoPrograma();
		situacao.setAvaliacaoPrograma(avalPrograma);
		situacao.setPessoaFisica(getUsuarioLogado().getPessoaFisica());
		situacao.setDataCadastro(new Date());
		situacao.setDescricao(textoJustificativa);
		situacao.setTipo(tipoSituacao);
		
		try {
	
			save(situacao);
			avalPrograma.setSituacao(situacao);
			update(avalPrograma);
			
			if (tipoSituacao.isTipoSituacaoEnvioEmail()){
				avalPrograma.setSituacaoAnterior(situacaoAnterior);
				envioEmailCoordenadorPrograma(avalPrograma);
				envioEmailProReitor(avalPrograma);
			}
			
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao salvar a situação da avaliação do programa '"+avalPrograma.getPrograma().getDescricao()+"'.",e);
		}
	}

	/**
	 * Remove a situacao atual da avaliação do programa e retorna para situação anterior. 
	 * Em caso de não existir uma situação anterior, a associação entre programa e periodo de avaliação é removida
	 * 
	 * @param avaliacaoPrograma
	 * @param tipoSituacao
	 * @param textoJustificativa
	 * @throws Exception
	 */
	public void removerSituacaoAtual(AvaliacaoPrograma avaliacaoPrograma) throws Exception {
		
		validateRemocao(avaliacaoPrograma);
		
		AvaliacaoPrograma avalPrograma = daoAvaliacao.findById(avaliacaoPrograma.getId());
		SituacaoAvaliacaoPrograma situacaoAtual = dao.findAtualByAvaliacaoPrograma(avaliacaoPrograma.getId());
		SituacaoAvaliacaoPrograma situacaoAnterior = dao.findAnteriorByAvaliacaoPrograma(avaliacaoPrograma.getId());

		try {

			if (ValidatorUtil.isNotEmpty(situacaoAnterior))
				avalPrograma.setSituacao(situacaoAnterior);
			else
				avalPrograma.setSituacao(null);
			
			update(avalPrograma);
			remove(situacaoAtual);

		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao remover a situação atual da avaliação do programa '"+avaliacaoPrograma.getPrograma().getDescricao()+"'.",e);
		}
		
	}
	
	/**
	 * Atualiza, em lote, a situação da avaliação dos programas para o tipo de situação informado
	 * 
	 * @param avaliacaoPrograma
	 * @param tipoSituacao
	 * @param textoJustificativa
	 * @throws Exception
	 */
	public void atualizarSituacao(List<AvaliacaoPrograma> avaliacaoProgramas, TipoSituacaoAvaliacaoPrograma tipoSituacao, String textoJustificativa) throws NegocioException{
		
		Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> situacoesNovas = new HashMap<AvaliacaoPrograma, SituacaoAvaliacaoPrograma>();
		
		for (AvaliacaoPrograma programa : avaliacaoProgramas) {
			
			validateAtualizacao(programa, tipoSituacao);
			
			SituacaoAvaliacaoPrograma situacaoAnterior = programa.getSituacao();
			
			SituacaoAvaliacaoPrograma situacao = new SituacaoAvaliacaoPrograma();
			situacao.setAvaliacaoPrograma(programa);
			situacao.setPessoaFisica(getUsuarioLogado().getPessoaFisica());
			situacao.setDataCadastro(new Date());
			situacao.setDescricao(textoJustificativa);
			situacao.setTipo(tipoSituacao);
			
			programa.setSituacao(situacao);
			programa.setSituacaoAnterior(situacaoAnterior);
			
			situacoesNovas.put(programa, situacao);
		}
		
		try {
			save(situacoesNovas.values());
			for (Entry<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> par : situacoesNovas.entrySet()){
				par.getKey().setSituacao(par.getValue());
			}
			save(situacoesNovas.keySet());
			
			if (tipoSituacao.isTipoSituacaoEnvioEmail()){
				envioEmailCoordenadorPrograma(situacoesNovas.keySet());
				envioEmailProReitor(situacoesNovas.keySet());
			}
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao salvar as situações da avaliação dos programas.",e);
		}
		
	}
	
	public void atualizarSituacao(Map<AvaliacaoPrograma, Long> mapAvaliacao, String textoJustificativa) throws NegocioException{
		
		Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> situacoesNovas = new HashMap<AvaliacaoPrograma, SituacaoAvaliacaoPrograma>();
		List<TipoSituacaoAvaliacaoPrograma> tiposSituacoes = new ArrayList<>();
		
		for (AvaliacaoPrograma programa : mapAvaliacao.keySet()) {
			
			TipoSituacaoAvaliacaoPrograma tipoSituacao = new TipoSituacaoAvaliacaoPrograma(mapAvaliacao.get(programa));
			
			if(!tiposSituacoes.contains(tipoSituacao))
				tiposSituacoes.add(tipoSituacao);
			
			validateAtualizacao(programa, tipoSituacao);
			
			SituacaoAvaliacaoPrograma situacaoAnterior = programa.getSituacao();
			
			SituacaoAvaliacaoPrograma situacao = new SituacaoAvaliacaoPrograma();
			situacao.setAvaliacaoPrograma(programa);
			situacao.setPessoaFisica(getUsuarioLogado().getPessoaFisica());
			situacao.setDataCadastro(new Date());
			situacao.setDescricao(textoJustificativa);
			situacao.setTipo(tipoSituacao);
			
			programa.setSituacao(situacao);
			programa.setSituacaoAnterior(situacaoAnterior);
			
			situacoesNovas.put(programa, situacao);
		}
		
		try {
			save(situacoesNovas.values());
			for (Entry<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> par : situacoesNovas.entrySet()){
				par.getKey().setSituacao(par.getValue());
			}
			
			save(situacoesNovas.keySet());
			
			for(TipoSituacaoAvaliacaoPrograma tipoSituacao : tiposSituacoes) {
				if (tipoSituacao.isTipoSituacaoEnvioEmail()){
					envioEmailCoordenadorPrograma(situacoesNovas.keySet());
					envioEmailProReitor(situacoesNovas.keySet());
				}
			}
			
			
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao salvar as situações da avaliação dos programas.",e);
		}
		
	}

	/**
	 * Remove, em lote, a situacao atual da avaliação do programa e retorna para situação anterior. 
	 * Em caso de não existir uma situação anterior, a associação entre programa e periodo de avaliação é removida
	 * 
	 * @param avaliacaoPrograma
	 * @param tipoSituacao
	 * @param textoJustificativa
	 * @throws Exception
	 */
	public void removerSituacaoAtual(List<AvaliacaoPrograma> avaliacaoProgramas) throws Exception {
		try {
			
			Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> situacoesAtuais = dao.findAtualByAvaliacaoPrograma(avaliacaoProgramas);
			Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> situacoesAnteriores = dao.findAnteriorByAvaliacaoPrograma(avaliacaoProgramas);
			
			List<SituacaoAvaliacaoPrograma> situacoesRemovidas = new ArrayList<>();
			List<AvaliacaoPrograma> avaliacoesRemovidas = new ArrayList<>();
			for (AvaliacaoPrograma programa : avaliacaoProgramas) {
				
				if (!situacoesAtuais.containsKey(programa))
					throw new NegocioException("Não foi encontrada a situação de avaliação do programa '"+programa.getPrograma().getDescricao()+"'.");
				
				SituacaoAvaliacaoPrograma situacaoAtual = situacoesAtuais.get(programa);
				
				if (situacoesAnteriores.containsKey(programa))
					programa.setSituacao(situacoesAnteriores.get(programa));
				else
					programa.setSituacao(null);
				
				situacoesRemovidas.add(situacaoAtual);
				if (ValidatorUtil.isEmpty(programa.getSituacao()))
					avaliacoesRemovidas.add(programa);
			}
			save(avaliacaoProgramas);
			avaliacaoProgramas.removeAll(avaliacoesRemovidas);
			remove(situacoesRemovidas);
			if (!avaliacoesRemovidas.isEmpty())
				remove(avaliacoesRemovidas);
			
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao remover as situações atuais da avaliação dos programas.",e);
		}
	}
	
	private String mensagemEmailCoordenador(AvaliacaoPrograma avalPrograma) {
		StringBuilder msg = new StringBuilder();
		
		msg.append("Prezado(a) Coordenador(a) de Programa,<br><br>");
		msg.append("Informamos que a situação da avaliação do Programa de Pós-Graduação abaixo foi atualizada:<br>");
		msg.append("Código do Programa: "+avalPrograma.getPrograma().getCodigo().trim().toUpperCase()+" <br>");
		msg.append("Programa: "+avalPrograma.getPrograma().getNome().trim().toUpperCase()+" <br>");
		msg.append("Instituição de Ensino: "+avalPrograma.getPrograma().getIesPrincipal().getNomeSigla().trim().toUpperCase()+" <br>");
		msg.append("Modalidade: "+avalPrograma.getPrograma().getModalidade().getNome().trim().toUpperCase()+" <br>");
		msg.append("Área de Avaliação: "+avalPrograma.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome().trim().toUpperCase()+" <br>");
		msg.append("Área Básica: "+avalPrograma.getPrograma().getAreaConhecimento().getNome().trim().toUpperCase()+" <br>");
		
		if (ValidatorUtil.isNotEmpty(avalPrograma.getPrograma().getCoordenadorPrograma()))
			msg.append("Coordenador(a): "+avalPrograma.getPrograma().getCoordenadorPrograma().getNome().trim().toUpperCase()+" <br><br>");
		
		msg.append("A situação alterou");
		
		if (ValidatorUtil.isNotEmpty(avalPrograma.getSituacaoAnterior()))
			msg.append(" de "+TipoSituacaoAvaliacaoPrograma.getNomeSituacaoAvaliacao(avalPrograma.getSituacaoAnterior().getTipo().getId()).trim().toUpperCase());
		
		msg.append(" para "+TipoSituacaoAvaliacaoPrograma.getNomeSituacaoAvaliacao(avalPrograma.getSituacao().getTipo().getId()).trim().toUpperCase()+
				", no dia "+StringUtil.formataData(avalPrograma.getSituacao().getDataCadastro())+".");
		
		return msg.toString();
	}
	
	private String mensagemEmailProReitor(AvaliacaoPrograma avalPrograma) {
		StringBuilder msg = new StringBuilder();
		
		msg.append("Prezado(a) Pró-reitor(a),<br><br>");
		msg.append("Informamos que a situação da avaliação do Programa de Pós-graduação abaixo foi atualizada:<br>");
		msg.append("Código do Programa: "+avalPrograma.getPrograma().getCodigo().trim().toUpperCase()+" <br>");
		msg.append("Programa: "+avalPrograma.getPrograma().getNome().trim().toUpperCase()+" <br>");
		msg.append("Instituição de Ensino: "+avalPrograma.getPrograma().getIesPrincipal().getNomeSigla().trim().toUpperCase()+" <br>");
		msg.append("Modalidade: "+avalPrograma.getPrograma().getModalidade().getNome().trim().toUpperCase()+" <br>");
		msg.append("Área de Avaliação: "+avalPrograma.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome().trim().toUpperCase()+" <br>");
		msg.append("Área Básica: "+avalPrograma.getPrograma().getAreaConhecimento().getNome().trim().toUpperCase()+" <br>");

		if (ValidatorUtil.isNotEmpty(avalPrograma.getPrograma().getCoordenadorPrograma()))
			msg.append("Coordenador(a): "+avalPrograma.getPrograma().getCoordenadorPrograma().getNome().trim().toUpperCase()+" <br><br>");
		
		msg.append("A situação alterou");
		
		if (ValidatorUtil.isNotEmpty(avalPrograma.getSituacaoAnterior()))
			msg.append(" de "+TipoSituacaoAvaliacaoPrograma.getNomeSituacaoAvaliacao(avalPrograma.getSituacaoAnterior().getTipo().getId()).trim().toUpperCase());
		
		msg.append(" para "+TipoSituacaoAvaliacaoPrograma.getNomeSituacaoAvaliacao(avalPrograma.getSituacao().getTipo().getId()).trim().toUpperCase()+
				", no dia "+StringUtil.formataData(avalPrograma.getSituacao().getDataCadastro())+".");
		
		return msg.toString();
	}
	
	private void envioEmailCoordenadorPrograma(AvaliacaoPrograma avalPrograma){
		envioEmailCoordenadorPrograma(CollectionUtil.createSet(avalPrograma));
	}

	
	private void envioEmailProReitor(AvaliacaoPrograma avalPrograma){
		envioEmailProReitor(CollectionUtil.createSet(avalPrograma));		
	}
	
	private void envioEmailCoordenadorPrograma(Collection<AvaliacaoPrograma> avalProgramas){
		
		Map<Programa,CoordenadorPrograma> coordenadores = getDao(CoordenadorProgramaDao.class)
				.findPrincipalByPrograma(SucupiraUtil.getIdsObjetos(avalProgramas, "programa.id"));
		
		for (AvaliacaoPrograma avalPrograma : avalProgramas){
			
			if (coordenadores.containsKey(avalPrograma.getPrograma()))
				avalPrograma.getPrograma().setCoordenadorPrograma(coordenadores.get(avalPrograma.getPrograma()));
			
			if (ValidatorUtil.isNotEmpty(avalPrograma.getPrograma().getCoordenadorPrograma())
					&& ValidatorUtil.isNotEmpty(avalPrograma.getPrograma().getCoordenadorPrograma().getPessoa().getCorreioEletronico())){
				enviarEmail(avalPrograma.getPrograma().getCoordenadorPrograma().getPessoa().getCorreioEletronico().getDsCorreioEletronico(), 
						"PLATAFORMA SUCUPIRA - Avaliação de Programa", 
						mensagemEmailCoordenador(avalPrograma));
			}
		}
	}
	
	private void envioEmailProReitor(Collection<AvaliacaoPrograma> avalProgramas){

		Map<Programa,CoordenadorPrograma> coordenadores = getDao(CoordenadorProgramaDao.class)
				.findPrincipalByPrograma(SucupiraUtil.getIdsObjetos(avalProgramas, "programa.id"));
		Map<InstituicaoEnsino, ProReitor> prs = getDao(ProReitorDao.class)
				.findAllByIes(SucupiraUtil.getIdsObjetos(avalProgramas, "programa.iesPrincipal.id"));
		
		for (AvaliacaoPrograma avalPrograma : avalProgramas){
			
			if (coordenadores.containsKey(avalPrograma.getPrograma()))
				avalPrograma.getPrograma().setCoordenadorPrograma(coordenadores.get(avalPrograma.getPrograma()));
		
			ProReitor pr = null;
			if (prs.containsKey(avalPrograma.getPrograma().getIesPrincipal()))
				pr = prs.get(avalPrograma.getPrograma().getIesPrincipal());
			
			if (ValidatorUtil.isNotEmpty(pr)
					&& ValidatorUtil.isNotEmpty(pr.getPessoa().getCorreioEletronico())){
				enviarEmail(pr.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), 
						"PLATAFORMA SUCUPIRA - Avaliação de Programa", 
						mensagemEmailProReitor(avalPrograma));
			}
		}
		
	}
	
	private void validateAtualizacao(AvaliacaoPrograma avaliacaoPrograma, TipoSituacaoAvaliacaoPrograma tipoSituacao) throws NegocioException{
		SituacaoAvaliacaoPrograma situacaoAtual = dao.findAtualByAvaliacaoPrograma(avaliacaoPrograma.getId());
		AvaliacaoPrograma avalPrograma = getGenericDao().findByPrimaryKey(avaliacaoPrograma);
		
		if (ValidatorUtil.isEmpty(avalPrograma))
			throw new NegocioException("O programa '"+avaliacaoPrograma.getPrograma().getDescricao()+"' não está registrado para avaliação de programas no período selecionado.");
		
		if (situacaoAtual != null && situacaoAtual.getTipo().getId() == tipoSituacao.getId())
			throw new NegocioException("O programa '"+avaliacaoPrograma.getPrograma().getDescricao()+"' já se encontra na situação de avaliação '"
					+situacaoAtual.getTipo().getDescricao()+"'.");
		
		getGenericDao().detach(avalPrograma);
	}
	
	private void validateRemocao(AvaliacaoPrograma avaliacaoPrograma) throws NegocioException{
		SituacaoAvaliacaoPrograma situacaoAtual = dao.findAtualByAvaliacaoPrograma(avaliacaoPrograma.getId());
		AvaliacaoPrograma avalPrograma = daoAvaliacao.findById(avaliacaoPrograma.getId());
		
		if (ValidatorUtil.isEmpty(avalPrograma))
			throw new NegocioException("O programa '"+avaliacaoPrograma.getPrograma().getDescricao()+"' não está registrado para avaliação de programas no período selecionado.");
		
		if (situacaoAtual == null)
			throw new NegocioException("Não foi encontrada a situação de avaliação do programa '"+avaliacaoPrograma.getPrograma().getDescricao()+"'.");
	}
}
