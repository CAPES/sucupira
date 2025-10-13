package br.gov.capes.corporativo.validador;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import org.apache.commons.validator.routines.EmailValidator;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

public class PessoaFisicaValidador {
	
	@Inject
	private PaisDao daoPais;

	@Inject
	private PessoaFisicaDao daoPessoaFisica;
	
	@Inject
	private IdentificadorRegistradoDao daoIdentificador;
	
	private TipoIdentificadorRegistrado CPF = new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF);
	private TipoIdentificadorRegistrado PASSAPORTE = new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PASSAPORTE);
	private TipoIdentificadorRegistrado ORCID = new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID);
	
	public PessoaFisicaValidador(PaisDao daoPais, PessoaFisicaDao daoPessoaFisica,
			IdentificadorRegistradoDao daoIdentificador) {
		super();
		this.daoPais = daoPais;
		this.daoPessoaFisica = daoPessoaFisica;
		this.daoIdentificador = daoIdentificador;
	}
	
	public PessoaFisicaValidador() {
		super();
	}

	public void validaCadastro(PessoaFisica entidade) throws NegocioException {
		
		if (entidade == null)
			throw new NegocioException("Dados de pessoa não informado.");

		validaDadosObrigatorios(entidade);
		
		validaIdentificadores(entidade);
		
		validaAssociacaoIdentificadorPessoa(entidade);
	}
	
	public void validaCadastroSemAbreviatura(PessoaFisica entidade) throws NegocioException {
		
		if (entidade == null)
			throw new NegocioException("Dados de pessoa não informado.");

		validaDadosObrigatoriosSemAbreviaturas(entidade);
		
		validaIdentificadores(entidade);
		
		validaAssociacaoIdentificadorPessoa(entidade);
	}

	private void validaAssociacaoIdentificadorPessoa(PessoaFisica entidade) throws NegocioException {
		/*
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		if (entidade.getId() == 0) {
			IdentificadorRegistrado cpf = null;
			IdentificadorRegistrado passaporte = null;
			for (IdentificadorRegistrado identificador : entidade.getIdentificadoresRegistrados()) {
				if (identificador.getTipoIdentificadorRegistrado().equals(CPF)) {
					cpf = identificador;
				} else if (identificador.getTipoIdentificadorRegistrado().equals(PASSAPORTE)) {
					passaporte = identificador;
				}
			}
			
			if (cpf != null) {
				IdentificadorRegistrado identificador = daoIdentificador.findByTipoNumero(CPF.getId(), 
						cpf.getNumeroIdentificadorRegistrado());
				if (identificador != null) {
					erros.addErro("O '"+CPF.getDescricao()
							+"' informado está associado a uma pessoa já cadastrada na base.", "Identificador");
				}
			}
			
			if (passaporte != null) {
				IdentificadorRegistrado identificador = daoIdentificador.findByTipoNumero(PASSAPORTE.getId(), passaporte.getNumeroIdentificadorRegistrado());
				if (identificador != null) {
					erros.addErro("O '"+PASSAPORTE.getDescricao()
							+"' informado está associado a uma pessoa já cadastrada na base.", "Identificador");
				}
			}
		} else {
			List<IdentificadorRegistrado> identificadores = daoIdentificador.findAllIdentificadores(entidade.getId());
			forIdentificador: for (IdentificadorRegistrado identificador : identificadores) {
				for (IdentificadorRegistrado dto : entidade.getIdentificadoresRegistrados()) {
					if (dto.getId() == identificador.getId() 
							&& (dto.getTipoIdentificadorRegistrado().getId() != identificador.getTipoIdentificadorRegistrado().getId()
								|| !dto.getNumeroIdentificadorRegistrado().equalsIgnoreCase(identificador.getNumeroIdentificadorRegistrado()))) {
						erros.addErro("Não é permitido alterar um identificador já cadastrado.","Identificador");
						break forIdentificador;
					}
				}
			}
		}
		
		if(daoIdentificador.existeIdentificador(entidade.getId(), entidade.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), entidade.getPaisExpedidor() != null ? entidade.getPaisExpedidor().getId() : Pais.PAIS_BRASIL))
			throw new NegocioException("Já existe um " + entidade.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador() + 
					" de número " + entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() + 
					" para o país " + entidade.getPaisExpedidor() != null ? entidade.getPaisExpedidor().getNmPais() : "Brasil");
		
		if (!erros.isEmpty()) {
			throw new NegocioException(erros);
		}
		*/
	}

	private void validaIdentificadores(PessoaFisica entidade) throws NegocioException {
		/*
		List<Pais> paises = daoPais.findAllOrdenadoNome();
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (IdentificadorRegistrado dto : entidade.getIdentificadoresRegistrados()) {
			
			if (dto.getId() == 0) {
				if (ValidatorUtil.isEmpty(dto.getNumeroIdentificadorRegistrado())) {
					erros.addErro("O número do identificador é de preenchimento obrigatório.");
				}
				if (ValidatorUtil.isEmpty(dto.getTipoIdentificadorRegistrado())) {
					erros.addErro("O tipo do identificador é de preenchimento obrigatório.");
				} else if (dto.getTipoIdentificadorRegistrado().equals(CPF)) {
					if (!ValidatorUtil.isCpfValido(dto.getNumeroIdentificadorRegistrado())){
						erros.addErro("O CPF informado é inválido.");
					}
					
					if (ValidatorUtil.isEmpty(dto.getPaisExpedidor())) {
						erros.addErro("O país expedidor é de preenchimento obrigatório.");
					} else {
						Pais pais = null;
						for (Pais p : paises) {
							if (dto.getPaisExpedidor().getId() ==p.getId() 
									|| dto.getPaisExpedidor().getCdPaisIso().equals(p.getCdPaisIso())) {
								pais = p;
								break;
							}
						}
						
						if (pais == null || !pais.isPaisBrasil()) {						
							erros.addErro("O identificador do tipo '"+CPF.getDescricao()
								+"' deve possuir 'Brasil' como país expedidor.");
						}
					}
				} else if (dto.getTipoIdentificadorRegistrado().equals(PASSAPORTE)) {
					if (ValidatorUtil.isEmpty(dto.getPaisExpedidor())) {
						erros.addErro("O país expedidor é de preenchimento obrigatório.");
					} else { 
						Pais pais = null;
						for (Pais p : paises) {
							if (dto.getPaisExpedidor().getId() ==p.getId() 
									|| (ValidatorUtil.isNotEmpty(dto.getPaisExpedidor().getCdPaisIso()) 
											&& dto.getPaisExpedidor().getCdPaisIso().equals(p.getCdPaisIso()))) {
								pais = p;
								break;
							}
						}
						
						if (pais == null) {
							erros.addErro("O país expedidor informado para o identificador não existe ou é inválido.");
						}
					}
				} else if (dto.getTipoIdentificadorRegistrado().equals(ORCID)
							&& !ValidatorUtil.isORCIdValido(dto.getNumeroIdentificadorRegistrado())) {
					erros.addErro("O ORCid informado é inválido.");
				}
				
				if (!erros.isEmpty()) {
					break;
				}
			}
		}
		
		if (!erros.isEmpty()) {
			throw new NegocioException(erros);
		}
		
		int numCpf = 0;
		for (IdentificadorRegistrado dto : entidade.getIdentificadoresRegistrados()) {
			if (dto.getTipoIdentificadorRegistrado().equals(CPF)) {
				numCpf++;
			}
		}
		
		if (numCpf > 1) {
			erros.addErro("Só é possível cadastrar um identificador do tipo '"+CPF.getDescricao()+"'.", "Identificador");
		}
		
		List<IdentificadorRegistrado> identificadores = new ArrayList<IdentificadorRegistrado>(entidade.getIdentificadoresRegistrados());
		forIdentificador: for (int i = 0; i < identificadores.size()-1; i++) {
			IdentificadorRegistrado identificador1 = identificadores.get(i);
			for (int j = i+1; j < identificadores.size(); j++) {
				IdentificadorRegistrado identificador2 = identificadores.get(j);
				if (identificador1.getTipoIdentificadorRegistrado().equals(identificador2.getTipoIdentificadorRegistrado()) 
						&& identificador1.getNumeroIdentificadorRegistrado().equals(identificador2.getNumeroIdentificadorRegistrado())) {
					erros.addErro("Alguns identificadores informados estão duplicados.");
					break forIdentificador;
				}
			}
		}
		
		if (!erros.isEmpty()) {
			throw new NegocioException(erros);
		}
		*/
	}

	private void validaDadosObrigatorios(PessoaFisica entidade) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (entidade.getId() == 0) {
			if (ValidatorUtil.isEmpty(entidade.getIdentificadorRegistrado())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Número do Documento");
			}
			if (ValidatorUtil.isEmpty(entidade.getNmPessoa())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Nome");
			}
			if (!ValidatorUtil.validaDate(entidade.getDtNascimento())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data de Nascimento");
			}
			if (ValidatorUtil.isEmpty(entidade.getTpGenero())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Sexo");
			}
			if (ValidatorUtil.isEmpty(entidade.getPais())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Nacionalidade");
			} else {
				Pais pais = daoPais.findByIdOrCodigoIso(entidade.getPais().getId(), entidade.getPais().getCdPaisIso());
				if (ValidatorUtil.isEmpty(pais)) {
					erros.addErro("O país informado não existe ou é inválido.","País");
				}
			}
		} else {
			PessoaFisica pf = daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, entidade.getId());
			if (pf == null) {
				erros.addErro("A pessoa informada não existe ou é inválida.");
			}
		}
		
//		if (ValidatorUtil.isEmpty(entidade.getCorreioEletronico())) {
//			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"E-mail");
//		} else if(!ValidatorUtil.isEmailValido(entidade.getCorreioEletronico().getDsCorreioEletronico())) {
//			erros.addErro(MensagensArquitetura.EMAIL_INVALIDO);
//		}
		
//		if (ValidatorUtil.isEmpty(entidade.getNomesAbreviados())) {
//			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Abreviatura");
//		} else {
//			
//			for (NomeAbnt abr : entidade.getNomesAbreviados()) {
//				if (ValidatorUtil.isEmpty(abr.getNmAbreviadoAbnt())) {
//					erros.addErro("Uma ou mais abreviaturas não foram preenchidas.","Abreviatura");
//					break;
//				}
//			}
//			
//			boolean existePrincipal = false;
//			for (NomeAbnt abr : entidade.getNomesAbreviados()) {
//				if (abr.isPrincipal() || abr.isNomeAbntPrincipal()) {
//					existePrincipal = true;
//					break;
//				}
//			}
//			
//			if (!existePrincipal)
//				erros.addErro("É necessário informar uma abreviatura como principal.");
//		}
		
//		if (entidade.getId() > 0) {
//			for (CorreioEletronico ce : entidade.getEmails()) {
//				if (ValidatorUtil.isNotEmpty(ce.getDsCorreioEletronico()) && entidade.getCorreioEletronico() != null
//						&& ValidatorUtil.isNotEmpty(entidade.getCorreioEletronico().getDsCorreioEletronico())
//						&& !EmailValidator.getInstance().isValid(ce.getDsCorreioEletronico())
//						&& !ce.getDsCorreioEletronico().equals(entidade.getCorreioEletronico().getDsCorreioEletronico())) {
//					erros.addErro("Está associado a esta pessoa um endereço de email inválido: "
//							+ ce.getDsCorreioEletronico() + ". Entre em contato com a administração do sistema.");
//				}
//			}
//		}
		
//		if(ValidatorUtil.isNotEmpty(entidade.getIdentificadorRegistrado()) &&
//				 ValidatorUtil.isNotEmpty(entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())) {
//			List<IdentificadorRegistrado> identificadores = daoIdentificador.findAllIdentificadores(entidade.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
//					entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()); 
//			
//			IdentificadorRegistrado ident; 
//			if(!ValidatorUtil.isEmpty(identificadores)) {
//				ident = identificadores.get(0);
//
//				if(!ident.getNumeroIdentificadorRegistrado().equals(entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()) ||
//						ident.getTipoIdentificadorRegistrado().getId() != entidade.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId()) {
//					throw new NegocioException("Não é permitida a alteração do Documento.");
//				}
//			}
//		}
//		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	public void validaDadosObrigatoriosSemAbreviaturas(PessoaFisica entidade) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (entidade.getId() == 0) {
			if (ValidatorUtil.isEmpty(entidade.getIdentificadorRegistrado())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Número do Documento");
			}
			if (ValidatorUtil.isEmpty(entidade.getNmPessoa())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Nome");
			}
			if (!ValidatorUtil.validaDate(entidade.getDtNascimento())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data de Nascimento");
			}
			if (ValidatorUtil.isEmpty(entidade.getTpGenero())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Sexo");
			}
			if (ValidatorUtil.isEmpty(entidade.getPais())) {
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Nacionalidade");
			} else {
				Pais pais = daoPais.findByIdOrCodigoIso(entidade.getPais().getId(), entidade.getPais().getCdPaisIso());
				if (ValidatorUtil.isEmpty(pais)) {
					erros.addErro("O país informado não existe ou é inválido.","País");
				}
			}
		} else {
			PessoaFisica pf = daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, entidade.getId());
			if (pf == null) {
				erros.addErro("A pessoa informada não existe ou é inválida.");
			}
		}
		
		if (ValidatorUtil.isEmpty(entidade.getCorreioEletronico())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"E-mail");
		} else if(!ValidatorUtil.isEmailValido(entidade.getCorreioEletronico().getDsCorreioEletronico())) {
			erros.addErro(MensagensArquitetura.EMAIL_INVALIDO);
		}
		
		if (entidade.getId() > 0) {
			for (CorreioEletronico ce : entidade.getEmails()) {
				if (ValidatorUtil.isNotEmpty(ce.getDsCorreioEletronico()) && entidade.getCorreioEletronico() != null
						&& ValidatorUtil.isNotEmpty(entidade.getCorreioEletronico().getDsCorreioEletronico())
						&& !EmailValidator.getInstance().isValid(ce.getDsCorreioEletronico())
						&& !ce.getDsCorreioEletronico().equals(entidade.getCorreioEletronico().getDsCorreioEletronico())) {
					erros.addErro("Está associado a esta pessoa um endereço de email inválido: "
							+ ce.getDsCorreioEletronico() + ". Entre em contato com a administração do sistema.");
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(entidade.getIdentificadorRegistrado()) &&
				 ValidatorUtil.isNotEmpty(entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())) {
			List<IdentificadorRegistrado> identificadores = daoIdentificador.findAllIdentificadores(entidade.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
					entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()); 
			
			IdentificadorRegistrado ident; 
			if(!ValidatorUtil.isEmpty(identificadores)) {
				ident = identificadores.get(0);

				if(!ident.getNumeroIdentificadorRegistrado().equals(entidade.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()) ||
						ident.getTipoIdentificadorRegistrado().getId() != entidade.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId()) {
					throw new NegocioException("Não é permitida a alteração do Documento.");
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

}
