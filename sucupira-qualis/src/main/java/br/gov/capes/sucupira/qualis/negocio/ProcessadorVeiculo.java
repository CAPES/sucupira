package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dao.IdentificadorVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.HistoricoAlteracaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoIdentificadorVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os Veículos de publicação.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorVeiculo extends ProcessadorSucupira{
	
	@Inject
	private VeiculoPublicacaoQualisDao dao;
	
	/**
	 * Responsável por alterar um veículo de publicação e seu identificador.
	 * 
	 * @param veiculo
	 * @param ativo 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void alterar(VeiculoPublicacao veiculo, String issnSugerido, String tituloSugerido, boolean ativo, List<VeiculoPublicacao> veiculosSemelhantes) throws NegocioException, DAOException{
		String issnAnterior = StringUtil.trim(ValidatorUtil.isEmpty(veiculo.getIdentificadorTitulo()) ? "" : veiculo.getIdentificador().getCodigo());
		String tituloAnterior = StringUtil.trim(veiculo.getTitulo());
		boolean situacaoAnterior = veiculo.isAtivo();
		String tituloAscii = StringUtil.trim(veiculo.getTituloAscii());
		
		issnSugerido = StringUtil.trim(issnSugerido);
		tituloSugerido = StringUtil.trim(tituloSugerido).toUpperCase();
		
		validate(issnSugerido, tituloSugerido);
		
		if(issnSugerido.equals(issnAnterior) && tituloSugerido.equals(tituloAnterior) && situacaoAnterior == ativo)
			throw new NegocioException("Não houve alterações nos dados atuais do veículo de publicação.");
		
		IdentificadorVeiculo identificadorSugerido = getDao(IdentificadorVeiculoDao.class).findByExactField(IdentificadorVeiculo.class, "codigo", issnSugerido);
		
		if(ValidatorUtil.isEmpty(identificadorSugerido)){
			identificadorSugerido = new IdentificadorVeiculo();
			identificadorSugerido.setCodigo(issnSugerido);
			identificadorSugerido.setVeiculo(veiculo);
			TipoIdentificadorVeiculoPublicacao tipo = new TipoIdentificadorVeiculoPublicacao();
			tipo.setId(TipoIdentificadorVeiculoPublicacao.ISSN);
			identificadorSugerido.setTipo(tipo);
			identificadorSugerido.setAtivo(true);
			
			if(veiculo.isPrincipal())
				getGenericDao().updateFields(IdentificadorVeiculo.class, veiculo.getIdentificador().getId(), new String[]{"ativo","veiculo.id"}, new Object[]{false,null});
			
			veiculo.setIdentificador(identificadorSugerido);
			
			save(identificadorSugerido);
		}else{
			if(veiculo.isPrincipal() && isHouveAlteracaoIssn(issnAnterior, issnSugerido)){
				getGenericDao().updateFields(IdentificadorVeiculo.class, veiculo.getIdentificador().getId(), new String[]{"ativo","veiculo.id"}, new Object[]{false,null});
				
				if(identificadorSugerido.getVeiculo() == null)
					getGenericDao().updateFields(IdentificadorVeiculo.class, identificadorSugerido.getId(), new String[]{"ativo","veiculo.id"}, new Object[]{true,veiculo.getId()});
				veiculo.setIdentificador(identificadorSugerido);
			}else if(!veiculo.isPrincipal() && identificadorSugerido.getVeiculo() == null){
				getGenericDao().updateFields(IdentificadorVeiculo.class, identificadorSugerido.getId(), new String[]{"ativo","veiculo.id"}, new Object[]{true,veiculo.getId()});
			}
		}
		
		if(isHouveAlteracaoTitulo(tituloAnterior, tituloSugerido))
			tituloAscii = StringUtil.toAscii(StringUtil.upperCase(tituloSugerido.trim()));
		
		getGenericDao().updateFields(VeiculoPublicacao.class, veiculo.getId(),
				new String[] { "titulo", "tituloAscii", "identificador.id", "ativo" },
				new Object[] { tituloSugerido, tituloAscii, identificadorSugerido.getId(), ativo });
		
		cadastraHistorico(veiculo, identificadorSugerido, issnAnterior, tituloAnterior, issnSugerido, tituloSugerido);
		
		if(veiculo.isPrincipal()){
			if(ValidatorUtil.isNotEmpty(veiculosSemelhantes)){
				for(VeiculoPublicacao v : veiculosSemelhantes){
					if(veiculo.getId() == v.getId()){
//						v.setIdentificador(identificadorSugerido);
//						
//						getGenericDao().updateField(VeiculoPublicacao.class, v.getId(), "identificador.id", identificadorSugerido.getId());
//						
//						cadastraHistorico(v, identificadorSugerido, issnAnterior, v.getTitulo(), issnSugerido, v.getTitulo());
						
						getGenericDao().updateFields(IdentificadorVeiculo.class, v.getIdentificador().getId(), new String[]{"ativo","veiculo.id"}, new Object[]{(isHouveAlteracaoIssn(issnAnterior, issnSugerido) ? true : ativo),v.getId()});
						break;
					}
				}
			}
		}
		
	}
	
	/**
	 * Responsável por definir o veículo principal vinculado a um ISSN.
	 * 
	 * @param v
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void definirPrincipal(VeiculoPublicacao v) throws NegocioException, DAOException{
		if(ValidatorUtil.isEmpty(v.getIdentificador()))
			throw new NegocioException("Esse veículo de publicação não possui ISSN para defini-lo como principal.");
		
		IdentificadorVeiculo issn = dao.findByPrimaryKey(IdentificadorVeiculo.class, v.getIdentificador().getId());
		
		if(issn.getVeiculo().equals(v))
			throw new NegocioException("Esse veículo de publicação já está definido como principal.");
		
		if(dao.existeVeiculoAssociadoTabelaIdentificador(v.getId()))
			throw new NegocioException("Esse veículo de publicação já está associado a um ISSN.");
		
		getGenericDao().updateField(IdentificadorVeiculo.class, issn.getId(), "veiculo.id", v.getId());
	}
	
	private void cadastraHistorico(VeiculoPublicacao v, IdentificadorVeiculo i, String issnAnterior, String tituloAnterior, String issnSugerido, String tituloSugerido) throws DAOException{
		HistoricoAlteracaoVeiculo historico = new HistoricoAlteracaoVeiculo();
		historico.setIdentificador(ValidatorUtil.isNotEmpty(i) ? i : null);
		historico.setVeiculo(v);
		historico.setIdentificadorAnterior(issnAnterior);
		historico.setIdentificadorAtual(issnSugerido);
		historico.setTituloAnterior(tituloAnterior);
		historico.setTituloAtual(tituloSugerido);
		save(historico);
	}
	
	/**
	 * 
	 * @param veiculoPrincipal
	 * @param veiculosUnificados
	 * @throws DAOException
	 */
	public void atualizaIssnLUnificacao(VeiculoPublicacao veiculoPrincipal, List<VeiculoPublicacao> veiculosUnificados) throws DAOException{
		Collection<Long> idsVeiculos = new ArrayList<Long>();
		Long idIssnL = null;
		
		if(ValidatorUtil.isNotEmpty(veiculoPrincipal.getIdentificadorL()))
			idIssnL = veiculoPrincipal.getIdentificadorL().getId();
		
		for(VeiculoPublicacao v : veiculosUnificados){
			idsVeiculos.add(v.getId());
			
			if(idIssnL == null && ValidatorUtil.isNotEmpty(v.getIdentificadorL()))
				idIssnL = v.getIdentificadorL().getId();
		}
		
		if(ValidatorUtil.isNotEmpty(idsVeiculos))
			getGenericDao().updateField(VeiculoPublicacao.class, idsVeiculos, "identificadorL.id", idIssnL);
	}
	
	/**
	 * 
	 * @param veiculoPrincipal
	 * @param veiculosUnificados
	 * @throws DAOException
	 */
	public void atualizaIssnLDesunificacao(VeiculoPublicacao veiculoPrincipal, List<VeiculoPublicacao> veiculosUnificados) throws DAOException{
		Collection<Long> idsVeiculos = new ArrayList<Long>();
		
		for(VeiculoPublicacao v : veiculosUnificados)
			if(!v.equals(veiculoPrincipal))
				idsVeiculos.add(v.getId());
		
		if(ValidatorUtil.isNotEmpty(idsVeiculos))
			getGenericDao().updateField(VeiculoPublicacao.class, idsVeiculos, "identificadorL.id", null);
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param v
	 * @return
	 */
	private void validate(String issnSugerido, String tituloSugerido) throws NegocioException{
		if(ValidatorUtil.isEmpty(issnSugerido))
			throw new NegocioException("O ISSN informado do veículo de publicação não deve está em branco.");
		
		if(ValidatorUtil.isEmpty(tituloSugerido))
			throw new NegocioException("O título informado do veículo de publicação não deve está em branco.");
		
		if(!StringUtil.isIssn(issnSugerido) || issnSugerido.length() != 9)
			throw new NegocioException("O formato do ISSN informado não é válido.");
	}
	
	private boolean isHouveAlteracaoIssn(String issnAnterior, String issnNovo){
		return ValidatorUtil.isNotEmpty(issnNovo) && !issnAnterior.equals(issnNovo);
	}
	
	private boolean isHouveAlteracaoTitulo(String tituloAnterior, String tituloNovo){
		return ValidatorUtil.isNotEmpty(tituloNovo) && !tituloAnterior.equals(tituloNovo);
	}
	
}