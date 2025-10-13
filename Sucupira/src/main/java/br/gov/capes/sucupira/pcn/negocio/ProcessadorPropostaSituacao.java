package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por validar e realizar as operações sobre situações de proposta de cursos novos
 * @author taekob
 *
 */

@Stateless
public class ProcessadorPropostaSituacao extends ProcessadorSucupira {

	@Inject
	private PropostaSituacaoDao dao;
	
	/**
	 * Cria uma nova situação e atribui como situação atual a proposta de cursos novos
	 * @param justificativa
	 * @param tipo
	 * @param usuario
	 * @param p
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvaAtribuiNovaSituacaoProposta(String justificativa, TipoSituacaoProposta tipo, PessoaFisica usuario, PropostaPrograma p) throws DAOException, NegocioException {
		valida(p,tipo,usuario);
		
		PropostaSituacao s = criaNovaSituacaoProposta(justificativa, tipo, usuario, p);
		save(s);
		atribuiSituacaoAtualProposta(p, s);
	}

	/**
	 * Cria uma nova situação e atribui como situação atual nas propostas de cursos novos
	 * @param justificativa
	 * @param tipo
	 * @param usuario
	 * @param p
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvaAtribuiNovaSituacaoProposta(String justificativa, TipoSituacaoProposta tipo, PessoaFisica usuario, List<PropostaPrograma> p) throws DAOException, NegocioException {
		valida(p,tipo,usuario);
		
		Map<PropostaPrograma, PropostaSituacao> s = criaNovaSituacaoProposta(justificativa, tipo, usuario, p);
		save(s.values());
		atribuiSituacaoAtualProposta(p, s);
	}
	
	/**
	 * Cria uma nova situação associada a proposta de cursos novos.
	 * Essa situação criada só está presente no histórico, não é atribuida como situação atual.
	 * 
	 * @param justificativa
	 * @param tipo
	 * @param usuario
	 * @param p
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvaNovaSituacaoProposta(String justificativa, TipoSituacaoProposta tipo, PessoaFisica usuario, PropostaPrograma p) throws DAOException, NegocioException{
		valida(p,tipo, usuario);
		
		PropostaSituacao s = criaNovaSituacaoProposta(justificativa, tipo, usuario, p);
		save(s);
	}
	
	/**
	 * Cria uma nova situação associada a proposta de cursos novos.
	 * Essa situação criada só está presente no histórico, não é atribuida como situação atual.
	 * 
	 * @param justificativa
	 * @param tipo
	 * @param usuario
	 * @param p
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvaNovaSituacaoProposta(String justificativa, TipoSituacaoProposta tipo, PessoaFisica usuario, List<PropostaPrograma> p) throws DAOException, NegocioException{
		valida(p,tipo, usuario);
		
		Map<PropostaPrograma, PropostaSituacao> s = criaNovaSituacaoProposta(justificativa, tipo, usuario, p);
		save(s.values());
	}
	
	
	public void salvaNovaSituacaoProposta(Map<PropostaPrograma, String> justificativas, TipoSituacaoProposta tipo, PessoaFisica usuario, List<PropostaPrograma> p) throws DAOException, NegocioException{
		valida(p,tipo, usuario);
		
		Map<PropostaPrograma, PropostaSituacao> s = criaNovaSituacaoProposta(justificativas, tipo, usuario, p);
		save(s.values());
	}
	
	/**
	 * Atribui uma situação como atual da proposta
	 * 
	 * @param p
	 * @param s
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void atribuiSituacaoAtualProposta(PropostaPrograma p, PropostaSituacao s) throws DAOException, NegocioException {
		
		if (ValidatorUtil.isEmpty(p) || ValidatorUtil.isEmpty(s))
			throw new NegocioException("Dados insuficientes para realizar a operação.");
		
		if (!dao.existeSituacaoAssociadaProposta(p.getId(), s.getId()))
			throw new NegocioException("A situação não está associada a proposta de curso novo.");
		
		getGenericDao().updateField(PropostaPrograma.class, p.getId(), "situacao.id", s.getId());
		p.setSituacaoAnterior(CloneUtil.clone(p.getSituacao()));
		p.setSituacao(s);
	}

	/**
	 * Atribui uma situação como atual da proposta
	 * 
	 * @param p
	 * @param s
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void atribuiSituacaoAtualProposta(List<PropostaPrograma> p, Map<PropostaPrograma,PropostaSituacao> s) throws DAOException, NegocioException {
		
		if (ValidatorUtil.isEmpty(p) || ValidatorUtil.isEmpty(s))
			throw new NegocioException("Dados insuficientes para realizar a operação.");
		
		Map<PropostaPrograma, PropostaSituacao> existe = dao.existeSituacaoAssociadaProposta(SucupiraUtil.getIdsObjetos(p), SucupiraUtil.getIdsObjetos(s.values()));
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (PropostaPrograma proposta : p){
			
			if (!existe.containsKey(proposta))
				erros.addErro("A proposta "+proposta.getNumeroAno()+" não possui associação com a situação informada.");
			else if (!existe.get(proposta).equals(s.get(proposta))){
				erros.addErro("A proposta "+proposta.getNumeroAno()+" não possui associação com a situação informada.");
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		for (PropostaPrograma proposta : p){
			
			getGenericDao().updateField(PropostaPrograma.class, proposta.getId(), "situacao.id", s.get(proposta).getId());
			proposta.setSituacaoAnterior(CloneUtil.clone(proposta.getSituacao()));
			proposta.setSituacao(s.get(proposta));
		}
	}
	
	/**
	 * @param justificativa
	 * @param tipo
	 * @param usuario
	 * @param p
	 * @return
	 * @throws DAOException
	 */
	private PropostaSituacao criaNovaSituacaoProposta(String justificativa, TipoSituacaoProposta tipo,
			PessoaFisica usuario, PropostaPrograma p) throws DAOException {
		
		PropostaSituacao s = new PropostaSituacao();
		s.setTipo(tipo);
		s.setProposta(p);
		s.setDescricao(justificativa);
		s.setDataCadastro(new Date());
		s.setPessoa(usuario);
		return s;
	}
	
	private Map<PropostaPrograma, PropostaSituacao> criaNovaSituacaoProposta(Map<PropostaPrograma, String> justificativas, TipoSituacaoProposta tipo,
			PessoaFisica usuario, List<PropostaPrograma> p) throws DAOException {
		
		Map<PropostaPrograma, PropostaSituacao> situacoes = new HashMap<>();
		
		for (PropostaPrograma proposta : p){
			
			PropostaSituacao s = new PropostaSituacao();
			s.setTipo(tipo);
			s.setProposta(proposta);
			s.setDescricao(justificativas.get(proposta));
			s.setDataCadastro(new Date());
			s.setPessoa(usuario);
			
			situacoes.put(proposta, s);
		}
		return situacoes;
	}
	
	private Map<PropostaPrograma, PropostaSituacao> criaNovaSituacaoProposta(String justificativa, TipoSituacaoProposta tipo,
			PessoaFisica usuario, List<PropostaPrograma> p) throws DAOException {
		
		Map<PropostaPrograma, PropostaSituacao> situacoes = new HashMap<>();
		
		for (PropostaPrograma proposta : p){
			
			PropostaSituacao s = new PropostaSituacao();
			s.setTipo(tipo);
			s.setProposta(proposta);
			s.setDescricao(justificativa);
			s.setDataCadastro(new Date());
			s.setPessoa(usuario);
			
			situacoes.put(proposta, s);
		}
		return situacoes;
	}
	
	private void valida(PropostaPrograma proposta, TipoSituacaoProposta tipo, PessoaFisica usuario) throws NegocioException{
		if (ValidatorUtil.isEmpty(proposta) || ValidatorUtil.isEmpty(tipo) || ValidatorUtil.isEmpty(usuario))
			throw new NegocioException("Dados insuficientes para realizar a operação.");
		
		PropostaSituacao situacaoAtual = dao.findSituacaoAtualPropostaPrograma(proposta.getId());
		if (situacaoAtual.getTipo().equals(tipo))
			throw new NegocioException("O processo requisitado já foi executado e a proposta já se encontra na situação '"+
					situacaoAtual.getTipo().getNome()+"'.");
	}
	
	private void valida(List<PropostaPrograma> propostas, TipoSituacaoProposta tipo, PessoaFisica usuario) throws NegocioException{
		if (ValidatorUtil.isEmpty(propostas) || ValidatorUtil.isEmpty(tipo) || ValidatorUtil.isEmpty(usuario))
			throw new NegocioException("Dados insuficientes para realizar a operação.");
		
		Map<PropostaPrograma, PropostaSituacao> situacaoAtual = dao.findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(propostas));

		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		for (PropostaPrograma proposta : propostas){
		
			if (situacaoAtual.get(proposta).getTipo().equals(tipo))
				erros.addErro("O processo requisitado já foi executado e a proposta já se encontra na situação '"+
						situacaoAtual.get(proposta).getTipo().getNome()+"'.");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
}
