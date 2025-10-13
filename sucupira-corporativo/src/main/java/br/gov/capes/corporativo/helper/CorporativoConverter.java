package br.gov.capes.corporativo.helper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.EnderecoFisicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.corporativo_pre.dominio.TelefonePre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;

/**
 * Responsável por converter as entidades do corporativo e corporativo_pre.
 * 
 * @author Thalisson Muriel
 *
 */
public class CorporativoConverter {
	
	/**
	 * Responsável por converter o tipo pessoa física
	 * 
	 * @param pessoaPre
	 * @return
	 * 13/07/22 - Alterado metodo para setar o objeto país expedidor retornado do serviço de cadastro de pessoa.
	 */
	public static PessoaFisica parsePessoaFisica(PessoaFisicaPre pessoaPre){
		if(pessoaPre == null)
			return null;
		
		PessoaFisica pessoa = new PessoaFisica();
		pessoa.setNmPessoa(pessoaPre.getNome());
		pessoa.setTpPessoa(pessoaPre.getTipo());
		pessoa.setPais(pessoaPre.getPais());
		pessoa.setPaisExpedidor(pessoaPre.getPaisExpedidor());
		pessoa.setTpGenero(pessoaPre.getGenero());
		pessoa.setCsEstadoCivil(pessoaPre.getEstadoCivil());
		pessoa.setNmMae(pessoaPre.getNomeMae());
		pessoa.setNmPai(pessoaPre.getNomePai());
		pessoa.setNmConjuge(pessoaPre.getNomeConjuge());
		pessoa.setDtNascimento(pessoaPre.getDtNascimento());
		pessoa.setIdMunicipioNascimento(pessoaPre.getMunicipio());
		pessoa.setUf(pessoaPre.getUf());
		pessoa.setAnObito(pessoaPre.getAnObito());
		pessoa.setIdentificadorRegistrado(parseIdentificador(pessoaPre.getIdentificador()));
		pessoa.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		pessoa.getIdentificadoresRegistrados().add(pessoa.getIdentificadorRegistrado());
		pessoa.setEnderecoFisico(parseEnderecoFisico(pessoaPre.getEnderecoFisico()));
		pessoa.setEnderecosFisicos( new ArrayList<EnderecoFisico>());
		pessoa.getEnderecosFisicos().add(pessoa.getEnderecoFisico());
		pessoa.setTelefone(parseTelefone(pessoaPre.getTelefone()));
		pessoa.setTelefones(new ArrayList<Telefone>());
		pessoa.getTelefones().add(pessoa.getTelefone());
		pessoa.setCorreioEletronico(parseCorreioEletronico(pessoaPre.getCorreioEletronico()));
		pessoa.setEmails(new ArrayList<CorreioEletronico>());
		pessoa.getEmails().add(pessoa.getCorreioEletronico());
		pessoa.setAbreviatura(parseNomeAbnt(pessoaPre.getAbreviatura()));
		pessoa.setNomesAbreviados(parseNomesAbnt(pessoaPre.getNomesAbreviados()));
		pessoa.setTituloPessoaFisica(parseTituloPessoaFisica(pessoaPre.getTituloPessoaFisica()));
		pessoa.setDsUsuarioUltimaAlteracao(pessoaPre.getDsUsuarioUltimaAlteracao());
		pessoa.setDhUltimaAlteracao(pessoaPre.getDhUltimaAlteracao());
		
		return pessoa;
	}
	
	/**
	 * Responsável pela conversão da entidade PessoaFisica  
	 * 
	 * @param pessoa
	 * @return
	 */
	public static PessoaFisicaPre parsePessoaFisicaPre(PessoaFisica pessoa){
		if(pessoa == null)
			return null;
		
		PessoaFisicaPre pessoaPre = new PessoaFisicaPre();
		pessoaPre.setNome(pessoa.getNmPessoa());
		pessoaPre.setTipo(pessoa.getTpPessoa());
		pessoaPre.setPais(pessoa.getPais());
		pessoaPre.setGenero(pessoa.getTpGenero());
		pessoaPre.setEstadoCivil(pessoa.getCsEstadoCivil());
		pessoaPre.setNomeMae(pessoa.getNmMae());
		pessoaPre.setNomePai(pessoa.getNmPai());
		pessoaPre.setNomeConjuge(pessoa.getNmConjuge());
		pessoaPre.setDtNascimento(pessoa.getDtNascimento());
		pessoaPre.setMunicipio(pessoa.getIdMunicipioNascimento());
		pessoaPre.setUf(pessoa.getUf());
		pessoaPre.setAnObito(pessoa.getAnObito());
		pessoaPre.setIdentificador(parseIdentificadorPre(pessoa.getIdentificadorRegistrado()));
		pessoaPre.setEnderecoFisico(parseEnderecoFisicoPre(pessoa.getEnderecoFisico()));
		pessoaPre.setTelefone(parseTelefonePre(pessoa.getTelefone()));
		pessoaPre.setCorreioEletronico(parseCorreioEletronicoPre(pessoa.getCorreioEletronico()));
		pessoaPre.setAbreviatura(parseNomeAbntPre(pessoa.getAbreviatura()));
		pessoaPre.setNomesAbreviados(parseNomesAbntPre(pessoa.getNomesAbreviados()));
		pessoaPre.setNomesAbreviadosRemovidos(parseNomesAbntPre(pessoa.getNomesAbreviadosRemovidos()));
		pessoaPre.setTituloPessoaFisica(parseTituloPessoaFisicaPre(pessoa.getTituloPessoaFisica()));

		pessoaPre.setDsIdentificadorRegistrado(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		pessoaPre.setTipoIdentificador(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
	
		pessoaPre.setDsUsuarioUltimaAlteracao("WEBSUCUPIRA");
		pessoaPre.setDhUltimaAlteracao(new Date());

				
		
		return pessoaPre;
	}

	
	 /* Responsável pela conversão da entidade PessoaFisica  
	 * 
	 * @param pessoa
	 * @return
	 */
	public static PessoaFisicaPre parsePessoaFisicaPreDocente(PessoaFisica pessoa){
		if(pessoa == null)
			return null;
		
		PessoaFisicaPre pessoaPre = new PessoaFisicaPre();
		pessoaPre.setNome(pessoa.getNmPessoa());
		pessoaPre.setTipo(pessoa.getTpPessoa());
		pessoaPre.setPais(pessoa.getPais());
		//Trata o prolbema da CK_PESSOA para novos registros que utilizam cpf ou passaporte que não está na base e não retorna o País expedidor.
		if(ValidatorUtil.isNotEmpty(pessoa.getPais())) {
			if(ValidatorUtil.isNotEmpty(pessoa.getPais().getSgPais()) && pessoa.getPais().getSgPais().equals("BRA")) {
				pessoaPre.setPaisExpedidor(pessoa.getPais());
			//Necessário a validação devido ao metodo ser utilizado no apcn e também no cadastro de docente.No apcn não tem opção de pais expedidor diferente do formulário de cadastro de docente.
			}else {
				if(ValidatorUtil.isNotEmpty(pessoa.getPaisExpedidor())) {
					pessoaPre.setPaisExpedidor(pessoa.getPaisExpedidor());
				}else {
					pessoaPre.setPaisExpedidor(pessoa.getPais());
				}
			}
			
		}
		
		pessoaPre.setGenero(pessoa.getTpGenero());
		pessoaPre.setEstadoCivil(pessoa.getCsEstadoCivil());
		pessoaPre.setNomeMae(pessoa.getNmMae());
		pessoaPre.setNomePai(pessoa.getNmPai());
		pessoaPre.setNomeConjuge(pessoa.getNmConjuge());
		pessoaPre.setDtNascimento(pessoa.getDtNascimento());
		pessoaPre.setMunicipio(pessoa.getIdMunicipioNascimento());
		pessoaPre.setUf(pessoa.getUf());
		pessoaPre.setAnObito(pessoa.getAnObito());
		pessoaPre.setIdentificador(parseIdentificadorPre(pessoa.getIdentificadorRegistrado()));
		pessoaPre.setEnderecoFisico(parseEnderecoFisicoPre(pessoa.getEnderecoFisico()));
		pessoaPre.setTelefone(parseTelefonePre(pessoa.getTelefone()));
		pessoaPre.setCorreioEletronico(parseCorreioEletronicoPre(pessoa.getCorreioEletronico()));
		pessoaPre.setAbreviatura(parseNomeAbntPre(pessoa.getAbreviatura()));
		pessoaPre.setNomesAbreviados(parseNomesAbntPre(pessoa.getNomesAbreviados()));
		pessoaPre.setNomesAbreviadosRemovidos(parseNomesAbntPre(pessoa.getNomesAbreviadosRemovidos()));
		pessoaPre.setTituloPessoaFisica(parseTituloPessoaFisicaPre(pessoa.getTituloPessoaFisica()));
		pessoaPre.setDsIdentificadorRegistrado(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		pessoaPre.setTipoIdentificador(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
		pessoaPre.setDsUsuarioUltimaAlteracao("WEBSUCUPIRA");
		pessoaPre.setDhUltimaAlteracao(new Date());

				
		
		return pessoaPre;
	}

	
	/**
	 * Responsável por converter o identificador registrado
	 * 
	 * @param identificadorPre
	 * @return
	 */
	public static IdentificadorRegistrado parseIdentificador(IdentificadorRegistradoPre identificadorPre){
		if(identificadorPre == null)
			return null;
		
		IdentificadorRegistrado identificador = new IdentificadorRegistrado();
		identificador.setDataExpedicao(identificadorPre.getDataExpedicao());
		identificador.setFimValidade(identificadorPre.getFimValidade());
		identificador.setInicioValidade(identificadorPre.getInicioValidade());
		identificador.setNomeOrgaoExpedidor(identificadorPre.getOrgaoExpedidor());
		identificador.setNumeroIdentificadorRegistrado(identificadorPre.getNumero());
		identificador.setPaisExpedidor(identificadorPre.getPaisExpedidor());
		identificador.setTipoIdentificadorRegistrado(identificadorPre.getTipo());
		identificador.setUfOrgaoExpediror(identificadorPre.getUfOrgaoExpediror());
		identificador.setDsUsuarioUltimaAlteracao(identificadorPre.getDsUsuarioUltimaAlteracao());
		identificador.setDhUltimaAlteracao(identificadorPre.getDhUltimaAlteracao());
		
		return identificador;
	}
	
	/**
	 * Responsável pela conversão da entidade IdentificadorRegistrado
	 * 
	 * @param identificador
	 * @return
	 */
	public static IdentificadorRegistradoPre parseIdentificadorPre(IdentificadorRegistrado identificador){
		if(identificador == null)
			return null;
		
		IdentificadorRegistradoPre identificadorPre = new IdentificadorRegistradoPre();
		identificadorPre.setDataExpedicao(identificador.getDataExpedicao());
		identificadorPre.setFimValidade(identificador.getFimValidade());
		identificadorPre.setInicioValidade(identificador.getInicioValidade());
		identificadorPre.setOrgaoExpedidor(identificador.getNomeOrgaoExpedidor());
		identificadorPre.setNumero(identificador.getNumeroIdentificadorRegistrado());
		identificadorPre.setPaisExpedidor(identificador.getPaisExpedidor());
		identificadorPre.setTipo(identificador.getTipoIdentificadorRegistrado());
		identificadorPre.setUfOrgaoExpediror(identificador.getUfOrgaoExpediror());
		identificadorPre.setDsUsuarioUltimaAlteracao("WEBSUCUPIRA");
		identificadorPre.setDhUltimaAlteracao(new Date());
				
		return identificadorPre;
	}
	
	public static EnderecoFisico parseEnderecoFisico(EnderecoFisicoPre enderecoPre){
		if(enderecoPre == null)
			return null;
		
		EnderecoFisico endereco = new EnderecoFisico();
		endereco.setDsLogradouro(enderecoPre.getDsLogradouro());
		endereco.setDsNumeroEndereco(enderecoPre.getDsNumeroEndereco());
		endereco.setDsComplemento(enderecoPre.getDsComplemento());
		endereco.setNmBairro(enderecoPre.getNmBairro());
		endereco.setNrCep(enderecoPre.getNrCep());
		endereco.setMunicipio(enderecoPre.getMunicipio());
		endereco.setPais(enderecoPre.getPais());
		endereco.setNmCidadeExterior(enderecoPre.getNmCidadeExterior());
		endereco.setTipoFinalidadeEndereco(enderecoPre.getTipoFinalidadeEndereco());
		endereco.setInPrincipalFinalidade(enderecoPre.getInPrincipalFinalidade());
		endereco.setDsUsuarioUltimaAlteracao(enderecoPre.getDsUsuarioUltimaAlteracao());
		endereco.setDhUltimaAlteracao(enderecoPre.getDhUltimaAlteracao());
		
		return endereco;
	}
	
	/**
	 * Método responsável pela conversão do EnderecoFisico
	 * 
	 * @param endereco
	 * @return
	 */
	public static EnderecoFisicoPre parseEnderecoFisicoPre(EnderecoFisico endereco){
		if(endereco == null)
			return null;
		
		EnderecoFisicoPre enderecoPre = new EnderecoFisicoPre();
		enderecoPre.setDsLogradouro(endereco.getDsLogradouro());
		enderecoPre.setDsNumeroEndereco(endereco.getDsNumeroEndereco());
		enderecoPre.setDsComplemento(endereco.getDsComplemento());
		enderecoPre.setNmBairro(endereco.getNmBairro());
		enderecoPre.setNrCep(endereco.getNrCep());
		enderecoPre.setMunicipio(endereco.getMunicipio());
		enderecoPre.setPais(endereco.getPais());
		enderecoPre.setNmCidadeExterior(endereco.getNmCidadeExterior());
		enderecoPre.setTipoFinalidadeEndereco(endereco.getTipoFinalidadeEndereco());
		enderecoPre.setInPrincipalFinalidade(endereco.getInPrincipalFinalidade());
		
		return enderecoPre;
	}
	
	public static Telefone parseTelefone(TelefonePre telefonePre){
		if(telefonePre == null)
			return null;
		
		Telefone telefone = new Telefone();
		telefone.setNrTelefone(telefonePre.getNrTelefone());
		telefone.setCdArea(telefonePre.getCdArea());
		telefone.setCdPais(telefonePre.getCdPais());
		telefone.setCdPrefixoNacional(telefonePre.getCdPrefixoNacional());
		telefone.setCsTipoFisico(telefonePre.getCsTipoFisico());
		telefone.setDsRamal(telefonePre.getDsRamal());
		telefone.setTipoFinalidadeEndereco(telefonePre.getTipo());
		telefone.setInPrincipalFinalidade(telefonePre.getInPrincipalFinalidade());
		
		return telefone;
	}
	
	/**
	 * Método responsável pela conversão da entidade de Telefone
	 * 
	 * @param telefone
	 * @return
	 */
	public static TelefonePre parseTelefonePre(Telefone telefone){
		if(telefone == null)
			return null;
		
		TelefonePre telefonePre = new TelefonePre();
		telefonePre.setNrTelefone(telefone.getNrTelefone());
		telefonePre.setCdArea(telefone.getCdArea());
		telefonePre.setCdPais(telefone.getCdPais());
		telefonePre.setCdPrefixoNacional(telefone.getCdPrefixoNacional());
		telefonePre.setCsTipoFisico(telefone.getCsTipoFisico());
		telefonePre.setDsRamal(telefone.getDsRamal());
		telefonePre.setTipo(telefone.getTipoFinalidadeEndereco());
		telefonePre.setInPrincipalFinalidade(telefone.getInPrincipalFinalidade());
		
		return telefonePre;
	}
	
	public static CorreioEletronico parseCorreioEletronico(CorreioEletronicoPre correioPre){
		if(correioPre == null)
			return null;
		
		CorreioEletronico correio = new CorreioEletronico();
		correio.setDsCorreioEletronico(correioPre.getDsCorreioEletronico());
		correio.setFinalidadeEndereco(correioPre.getFinalidadeEndereco());
		correio.setInPrincipalFinalidade(correioPre.getInPrincipalFinalidade());
		correio.setDsUsuarioUltimaAlteracao(correioPre.getDsUsuarioUltimaAlteracao());
		correio.setDhUltimaAlteracao(correioPre.getDhUltimaAlteracao());
		
		return correio;
	}
	
	/**
	 * Método responsável pela conversão da entidade CorreioEletronico
	 * 
	 * @param correio
	 * @return
	 */
	public static CorreioEletronicoPre parseCorreioEletronicoPre(CorreioEletronico correio){
		if(correio == null)
			return null;
		
		CorreioEletronicoPre correioPre = new CorreioEletronicoPre();
		correioPre.setDsCorreioEletronico(correio.getDsCorreioEletronico());
		correioPre.setFinalidadeEndereco(correio.getFinalidadeEndereco());
		correioPre.setInPrincipalFinalidade(correio.getInPrincipalFinalidade());
		
		return correioPre;
	}
	
	public static NomeAbnt parseNomeAbnt(NomeAbntPre abreviaturaPre){
		if(abreviaturaPre == null)
			return null;
		
		NomeAbnt abreviatura = new NomeAbnt();
		abreviatura.setNmAbreviadoAbnt(abreviaturaPre.getNmAbreviadoAbnt());
		abreviatura.setInPrincipal(abreviaturaPre.getInPrincipal());
		abreviatura.setNomeAbntPrincipal(abreviaturaPre.isNomeAbntPrincipal());
		abreviatura.setDsUsuarioUltimaAlteracao(abreviaturaPre.getDsUsuarioUltimaAlteracao());
		abreviatura.setDhUltimaAlteracao(abreviaturaPre.getDhUltimaAlteracao());
		
		return abreviatura;
	}
	
	/**
	 * Método responsável pela conversão da entidade NomeAbnt
	 * 
	 * @param abreviatura
	 * @return
	 */
	public static NomeAbntPre parseNomeAbntPre(NomeAbnt abreviatura){
		if(abreviatura == null)
			return null;
		
		NomeAbntPre abreviaturaPre = new NomeAbntPre();
		abreviaturaPre.setNmAbreviadoAbnt(abreviatura.getNmAbreviadoAbnt());
		abreviaturaPre.setInPrincipal(abreviatura.getInPrincipal());
		
		return abreviaturaPre;
	}
	
	public static List<NomeAbnt> parseNomesAbnt(Collection<NomeAbntPre> abreviaturasPre){
		if(abreviaturasPre == null)
			return null;
		
		List<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
		
		for(NomeAbntPre abreviaturaPre : abreviaturasPre){
			NomeAbnt abreviatura = new NomeAbnt();
			abreviatura.setNmAbreviadoAbnt(abreviaturaPre.getNmAbreviadoAbnt());
			abreviatura.setInPrincipal(abreviaturaPre.getInPrincipal());
			abreviatura.setDsUsuarioUltimaAlteracao(abreviaturaPre.getDsUsuarioUltimaAlteracao());
			abreviatura.setDhUltimaAlteracao(abreviaturaPre.getDhUltimaAlteracao());
			
			if(abreviaturaPre.getInPrincipal() != null && abreviaturaPre.getInPrincipal().equals('S'))
				abreviatura.setNomeAbntPrincipal(true);
			else
				abreviatura.setNomeAbntPrincipal(false);
			
			abreviaturas.add(abreviatura);
		}
		
		return abreviaturas;
	}
	
	/**
	 * Método responsável pela conversão do nome abreviado
	 * 
	 * @param abreviaturas
	 * @return
	 */
	public static Collection<NomeAbntPre> parseNomesAbntPre(Collection<NomeAbnt> abreviaturas){
		if(abreviaturas == null)
			return null;
		
		List<NomeAbntPre> abreviaturasPre = new ArrayList<NomeAbntPre>();
		
		for(NomeAbnt abreviatura : abreviaturas){
			NomeAbntPre abreviaturaPre = new NomeAbntPre();
			abreviaturaPre.setNmAbreviadoAbnt(abreviatura.getNmAbreviadoAbnt());
			abreviaturaPre.setInPrincipal(abreviatura.getInPrincipal());
			
			if(abreviatura.isPrincipal() || abreviatura.isNomeAbntPrincipal()){
				abreviaturaPre.setNomeAbntPrincipal(true);
				abreviaturaPre.setInPrincipal(new Character('S'));
			} else {
				abreviaturaPre.setNomeAbntPrincipal(false);
				abreviaturaPre.setInPrincipal(new Character('N'));
			}
			
			abreviaturasPre.add(abreviaturaPre);
		}
		
		return abreviaturasPre;
	}
	
	public static TituloPessoaFisica parseTituloPessoaFisica(TituloPessoaFisicaPre tituloPre){
		if(tituloPre == null)
			return null;
		
		TituloPessoaFisica titulo = new TituloPessoaFisica();
		titulo.setAreaConhecimento(tituloPre.getAreaConhecimento());
		titulo.setDataFimTitulo(tituloPre.getDataFimTitulo());
		titulo.setDataInicioTitulo(tituloPre.getDataInicioTitulo());
		titulo.setInstituicaoEnsino(tituloPre.getInstituicaoEnsino());
		
		if(ValidatorUtil.isEmpty(titulo.getInstituicaoEnsino().getPais()))
			titulo.getInstituicaoEnsino().setPais(new Pais());

		titulo.setGrauAcademico(tituloPre.getGrauAcademico());
		
		titulo.setDsUsuarioUltimaAlteracao(tituloPre.getDsUsuarioUltimaAlteracao());
		titulo.setDhUltimaAlteracao(tituloPre.getDhUltimaAlteracao());
		
		return titulo;
	}
	
	/**
	 * Método responsável pela conversão do TituloPessoaFisica
	 * 
	 * @param titulo
	 * @return
	 */
	public static TituloPessoaFisicaPre parseTituloPessoaFisicaPre(TituloPessoaFisica titulo){
		if(titulo == null)
			return null;
		
		TituloPessoaFisicaPre tituloPre = new TituloPessoaFisicaPre();
		tituloPre.setAreaConhecimento(titulo.getAreaConhecimento());
		tituloPre.setDataFimTitulo(titulo.getDataFimTitulo());
		tituloPre.setDataInicioTitulo(titulo.getDataInicioTitulo());
		tituloPre.setInstituicaoEnsino(titulo.getInstituicaoEnsino());
		
		if(ValidatorUtil.isEmpty(tituloPre.getInstituicaoEnsino().getPais()))
			tituloPre.getInstituicaoEnsino().setPais(new Pais());
		
		tituloPre.setGrauAcademico(titulo.getGrauAcademico());
		
		return tituloPre;
	}

}