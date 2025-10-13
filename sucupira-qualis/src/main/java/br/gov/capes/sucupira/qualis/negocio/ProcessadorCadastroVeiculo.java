package br.gov.capes.sucupira.qualis.negocio;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.negocio.IProcessadorVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dao.IdentificadorVeiculoDao;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoIdentificadorVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por cadastrar qualquer tipo de veículo de publicação na Base de Dados do Qualis.
 * Deve ser o único meio de entrada de veículos de publicação na base do Qualis.
 * 
 * @author Thalisson Muriel
 *
 */
public class ProcessadorCadastroVeiculo extends ProcessadorSucupira implements IProcessadorVeiculo{
	
	/**
	 * Responsável por cadastrar um veículo de publicação na base do qualis.
	 * 
	 * @param titulo
	 * @param codigo
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public VeiculoPublicacao cadastrarVeiculoPeriodico(String titulo, String codigo, String justificativa) throws NegocioException, DAOException{
		validate(codigo, titulo, getTipoIssn());
		
		IdentificadorVeiculo identificador = getDao(IdentificadorVeiculoDao.class).findByCodigo(codigo, getTipoIssn());
		
		if(ValidatorUtil.isNotEmpty(identificador) && identificador.isAtivo())
			throw new NegocioException("Já existe um veículo de publicação cadastrado com esse ISSN.");
		
		VeiculoPublicacao veiculo = new VeiculoPublicacao();
		veiculo.setTitulo(StringUtil.upperCase(titulo.trim()));
		veiculo.setTituloAscii(StringUtil.toAscii(StringUtil.upperCase(titulo.trim())));
		veiculo.setSubtipoProducao(getGenericDao().findByPrimaryKey(SubtipoProducao.class, SubtipoProducao.ARTIGO_EM_PERIODICO));
		veiculo.setJustificativa(justificativa);
		veiculo.setAtivo(true);
		
		save(veiculo);
		
		if(ValidatorUtil.isEmpty(identificador)){
			identificador = new IdentificadorVeiculo();
			identificador.setCodigo(StringUtil.upperCase(codigo.trim()));
			identificador.setTipo(new TipoIdentificadorVeiculoPublicacao(getTipoIssn()));
			identificador.setAtivo(true);
			identificador.setVeiculo(veiculo);
			
			save(identificador);
		}else if(!identificador.isAtivo()){
			identificador.setVeiculo(veiculo);
			identificador.setAtivo(true);
			getGenericDao().updateFields(IdentificadorVeiculo.class, identificador.getId(), new String[]{"ativo","veiculo.id"}, new Object[]{true,veiculo.getId()});
		}
		
		getGenericDao().updateField(VeiculoPublicacao.class, veiculo.getId(), "identificador.id", identificador.getId());
		
		veiculo.setIdentificador(identificador);
		
		return veiculo;
	}
	
	/**
	 * Responsável por cadastrar um veículo de livro na base do qualis.
	 * 
	 * @param titulo
	 * @param codigo
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public VeiculoPublicacao cadastrarVeiculoLivro(String titulo, String codigo) throws NegocioException, DAOException{
		validate(codigo, titulo, TipoIdentificadorVeiculoPublicacao.ISBN);
		
		if(getDao(IdentificadorVeiculoDao.class).existeCodigoIdentificadorByTipo(codigo, TipoIdentificadorVeiculoPublicacao.ISBN))
			throw new NegocioException("Já existe um veículo de publicação cadastrado com esse ISBN.");
		
		VeiculoPublicacao livro = new VeiculoPublicacao();
		livro.setTitulo(StringUtil.upperCase(titulo.trim()));
		livro.setTituloAscii(StringUtil.toAscii(StringUtil.upperCase(titulo.trim())));
		livro.setSubtipoProducao(getGenericDao().findByPrimaryKey(SubtipoProducao.class, SubtipoProducao.LIVRO));
		
		save(livro);
		
		IdentificadorVeiculo isbn = new IdentificadorVeiculo();
		isbn.setCodigo(StringUtil.upperCase(codigo.trim()));
		isbn.setTipo(new TipoIdentificadorVeiculoPublicacao(TipoIdentificadorVeiculoPublicacao.ISBN));
		isbn.setAtivo(true);
		isbn.setVeiculo(livro);
		
		save(isbn);
		
		getGenericDao().updateField(VeiculoPublicacao.class, livro.getId(), "identificador.id", isbn.getId());
		
		livro.setIdentificador(isbn);
		
		return livro;
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param v
	 * @return
	 */
	private void validate(String codigoSugerido, String tituloSugerido, int tipo) throws NegocioException{
		if(ValidatorUtil.isEmpty(codigoSugerido))
			throw new NegocioException("O " + getDescricaoIdentificador(tipo) + " informado do veículo de publicação não deve está em branco.");
		
		if(ValidatorUtil.isEmpty(tituloSugerido))
			throw new NegocioException("O título informado do veículo de publicação não deve está em branco.");
		
		if(isISSN(tipo) && (!StringUtil.isIssn(codigoSugerido) || codigoSugerido.length() != 9))
			throw new NegocioException("O formato do ISSN informado não é válido.");
		
		if(isISBN(tipo) && !StringUtil.isIsbn(codigoSugerido))
			throw new NegocioException("O formato do ISBN informado não é válido.");
	}
	
	private Integer getTipoIssn(){
		return new Integer(TipoIdentificadorVeiculoPublicacao.ISSN);
	}
	
	private boolean isISSN(Integer tipo){
		return tipo == TipoIdentificadorVeiculoPublicacao.ISSN;
	}
	
	private boolean isISBN(Integer tipo){
		return tipo == TipoIdentificadorVeiculoPublicacao.ISBN;
	}
	
	private String getDescricaoIdentificador(Integer tipo){
		String descricao = new String();
		
		if(tipo == TipoIdentificadorVeiculoPublicacao.ISSN)
			return "ISSN";
		else if(tipo == TipoIdentificadorVeiculoPublicacao.ISBN)
			return "ISBN";
		
		return descricao;
	}
	
}