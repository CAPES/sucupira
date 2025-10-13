package br.gov.capes.sucupira.indicadores.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dao.IndicadorDao;
import br.gov.capes.sucupira.indicadores.dominio.Indicador;
import br.gov.capes.sucupira.indicadores.dominio.IndicadorParametro;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoIndicador;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoIndicador;
import br.gov.capes.sucupira.indicadores.dominio.ValorParametro;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os indicadores.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorIndicadores extends ProcessadorSucupira{
	
	@Inject
	private IndicadorDao dao;
	
	/**
	 * Responsável por cadastrar um indicador.
	 * 
	 * @param indicador
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void cadastrar(Indicador indicador) throws NegocioException, DAOException{
		validate(indicador);
		
		indicador.setAtivo(true);
		indicador.setCategoria(getGenericDao().findByPrimaryKey(indicador.getCategoria()));
		
		save(indicador);
		
		for(IndicadorParametro p : indicador.getParametros()){
			p.setIndicador(indicador);
			
			if (p.getParametro().getId() == 0)
				save(p.getParametro());
			
			save(p);
			
			for(ValorParametro v : p.getValores()){
				v.setIndicadorParametro(p);
				save(v);
			}
		}
		
		SituacaoIndicador sit = new SituacaoIndicador();
		sit.setDhCadastro(new Date());
		sit.setIndicador(indicador);
		sit.setPessoa(getUsuarioLogado().getPessoaFisica());
		sit.setTipo(new TipoSituacaoIndicador(TipoSituacaoIndicador.PENDENTE_PUBLICACAO));
		
		save(sit);
		
	}
	
	/**
	 * Responsável por alterar um indicador.
	 * 
	 * @param indicador
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void alterar(Indicador indicador) throws NegocioException, DAOException{
		validate(indicador);
		
		if(ValidatorUtil.isNotEmpty(indicador.getParametrosRemovidos())){
			for(IndicadorParametro i : indicador.getParametrosRemovidos()){
				
				for(ValorParametro v : i.getValores())
					remove(v);
				
				remove(i);
			}
			
			indicador.setParametrosRemovidos(new ArrayList<IndicadorParametro>());
		}
		
		if(ValidatorUtil.isNotEmpty(indicador.getParametros())){
			for(IndicadorParametro i : indicador.getParametros()){
				if(ValidatorUtil.isNotEmpty(i.getValoresRemovidos())){
					for(ValorParametro v : i.getValoresRemovidos())
						if(indicador.getParametros().contains(v.getIndicadorParametro()))
							remove(v);
					
					i.setValoresRemovidos(new ArrayList<ValorParametro>());
				}
			}
		}
		
		for(IndicadorParametro p : indicador.getParametros()){
			p.setIndicador(indicador);
			
			saveOrUpdate(p);
			
			for(ValorParametro v : p.getValores()){
					v.setIndicadorParametro(p);
					save(v);
			}
		}
		
		update(indicador);
	}
	
	/**
	 * Responsável por remover um indicador.
	 * 
	 * @param indicador
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void remover(Indicador indicador) throws NegocioException, DAOException{
//		if(indicador.isPublicado())
//			throw new NegocioException("Não é possível remover este indicador pois o mesmo já foi publicado.");
		
		indicador.setAtivo(false);
		
		getGenericDao().updateField(Indicador.class, indicador.getId(), "ativo", false);
	}
	
	/**
	 * Responsável por publicar vários indicadores.
	 * 
	 * @param indicadores
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void publicar(List<Indicador> indicadores) throws NegocioException, DAOException{
		atualizarSituacaoPublicado(indicadores, true);
		atualizarTipoSituacao(indicadores, TipoSituacaoIndicador.PUBLICADO);
	}
	
	/**
	 * Responsável por estornar vários indicadores.
	 * 
	 * @param indicadores
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void estornar(List<Indicador> indicadores) throws NegocioException, DAOException{
		atualizarSituacaoPublicado(indicadores, false);
		atualizarTipoSituacao(indicadores, TipoSituacaoIndicador.ESTORNADO);
	}
	
	/**
	 * Responsável por mudar a situação de uma lista de indicadores
	 * @param indicadores
	 * @param tipoSituacao
	 * @throws DAOException 
	 */
	public void atualizarTipoSituacao(List<Indicador> indicadores, Long tipoSituacao) throws DAOException{
		
		Collection<Long> idsIndicadores = new ArrayList<Long>();
		
		for(Indicador i : indicadores){
			
			SituacaoIndicador sit = new SituacaoIndicador();
			sit.setDhCadastro(new Date());
			sit.setIndicador(i);
			sit.setPessoa(getUsuarioLogado().getPessoaFisica());
			sit.setTipo(new TipoSituacaoIndicador(tipoSituacao));
			
			save(sit);
			
		}
		
	}
	
	/**
	 * Responsável por publicar ou estornar os indicadores informados.
	 * 
	 * @param indicadores
	 * @param operacao
	 * @throws DAOException
	 */
	private void atualizarSituacaoPublicado(List<Indicador> indicadores, boolean operacao) throws DAOException{
		Collection<Long> idsIndicadores = new ArrayList<Long>();
		
		for(Indicador i : indicadores)
			idsIndicadores.add(i.getId());
		
//		if(ValidatorUtil.isNotEmpty(idsIndicadores))
//			getGenericDao().updateField(Indicador.class, idsIndicadores, "publicado", operacao);
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param indicador
	 * @throws NegocioException
	 */
	private void validate(Indicador indicador) throws NegocioException{
		if(dao.existeIndicador(indicador.getId(), indicador.getNome(), indicador.getCategoria().getId()))
			throw new NegocioException("Já existe um indicador cadastrado com o mesmo nome e categoria");
		
		if(indicador.isPublicado())
			throw new NegocioException("Não é possível alterar este indicador pois o mesmo já foi publicado.");
		
		if(ValidatorUtil.isEmpty(indicador.getParametros()))
			throw new NegocioException("É necessário adicionar pelo menos um parâmetro ao indicador.");
		
		if(ValidatorUtil.isNotEmpty(indicador.getParametros())){
			for(IndicadorParametro i : indicador.getParametros()){
				if(ValidatorUtil.isEmpty(i.getValores()))
					throw new NegocioException("É necessário informar pelo menos um valor para o parâmetro " + i.getParametro().getNome().toUpperCase() + ".");
				else{
					boolean existeValorPadrao = false;
					for(ValorParametro v : i.getValores())
						if(v.isPadrao())
							existeValorPadrao = true;
					
					if(!existeValorPadrao)
						throw new NegocioException("É necessário informar um valor padrão para o parâmetro " + i.getParametro().getNome().toUpperCase() + ".");
				}
			}
		}
	}
	
}