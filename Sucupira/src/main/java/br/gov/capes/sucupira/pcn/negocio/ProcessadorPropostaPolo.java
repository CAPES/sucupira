package br.gov.capes.sucupira.pcn.negocio;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.ExceptionHelper;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaPoloDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPolo;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dto.PoloSisuabDTO;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as 
 * instituições vinculadas à proposta
 */
@Stateless
public class ProcessadorPropostaPolo extends ProcessadorSucupira {
	
	@Inject
	private PropostaPoloDao propostaPoloDao;
	
	public void atualizarPolosDoPrograma(PropostaPrograma proposta, List<PropostaPolo> polos) throws NegocioException, DAOException{
		validarPolosParaAtualizacao(proposta, polos, true);
		excluirPolosExistentes(proposta);
		cadastrarPolos(proposta, polos);
	}

	private void cadastrarPolos(PropostaPrograma proposta, List<PropostaPolo> polos) throws DAOException {
		if (proposta.isEnsinoDistancia()) {
			for (PropostaPolo polo : polos){
				polo.setId(0);
				polo.setPropostaPrograma(proposta);
				saveOrUpdate(polo);
			}
		}
	}

	private void excluirPolosExistentes(PropostaPrograma proposta) throws DAOException {
		List<PropostaPolo> polosCadastrados = propostaPoloDao.findByProposta(proposta);

		if (ValidatorUtil.isNotEmpty(polosCadastrados)) {
			remove(polosCadastrados);
		}
		
	}
	
	public ListaMensagens validarPolosParaAtualizacao(PropostaPrograma proposta, List<PropostaPolo> polos, boolean lancaExcecao) throws NegocioException{
		ListaMensagens mensagens = new ListaMensagens();
		
		validarPropostaExistente(proposta, mensagens, lancaExcecao);

		if (mensagens.isEmpty()) {
			boolean isNaoPossuiPolos = proposta.getModalidadeEnsino() != null
					&& ModalidadeEnsino.MODALIDADE_EAD == proposta.getModalidadeEnsino().getId()
					&& ValidatorUtil.isEmpty(polos);
			if (lancaExcecao) {
				ExceptionHelper.throwIf(isNaoPossuiPolos, "Nenhum polo informado para o programa EAD.");
			} else {
				ExceptionHelper.addMsgIf(isNaoPossuiPolos, mensagens, "Nenhum polo informado para o programa EAD.");
			}
		}
		return mensagens;
	}
	
	public void validarPoloParaAdicaoAProposta(PropostaPolo polo, List<PropostaPolo> propostasAdicionadas, boolean isUsaPoloSisuab) throws NegocioException {
		ExceptionHelper.throwIf(polo == null, "Polo não informado.");

		ListaMensagemNegocio mensagens = new ListaMensagemNegocio();
		boolean isMunicipioPreenchido = ValidatorUtil.isNotEmpty(polo.getMunicipio()) && ValidatorUtil.isNotEmpty(polo.getMunicipio().getId());
		ExceptionHelper.addMsgIf(!isMunicipioPreenchido, mensagens, "O campo \"Município\" é obrigatório.");
		if (isUsaPoloSisuab) {
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getIdPoloSisuab()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Polo");
		} else {
			// Dados do Endereço do Polo
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getBairro()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome do Bairro");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getDescricaoTipoPolo()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Polo");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getLogradouro()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Logradouro");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getNumeroEndereco()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Número");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getComplementoEndereco()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Complemento");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getCepEndereco()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "CEP");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getLatitude()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Latitude");
			Boolean isLatitudeInvalida = ValidatorUtil.isNotEmpty(polo.getLatitude()) && !ValidatorUtil.isLatitudeValida(polo.getLatitude());
			ExceptionHelper.addMsgIf(isLatitudeInvalida, mensagens, MensagensArquitetura.CAMPO_INVALIDO, "Latitude");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getLongitude()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Longitude");
			Boolean isLongitudeInvalida = ValidatorUtil.isNotEmpty(polo.getLongitude()) && !ValidatorUtil.isLongitudeValida(polo.getLongitude());
			ExceptionHelper.addMsgIf(isLongitudeInvalida, mensagens, MensagensArquitetura.CAMPO_INVALIDO, "Longitude");
			// Dados do Mantenedor e Responsável
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getNomeMantenedor()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Mantenedor");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getEmailMantenedor()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail do Responsável");
			Boolean isEmailInvalido = ValidatorUtil.isNotEmpty(polo.getEmailMantenedor()) && !ValidatorUtil.isEmailValido(polo.getEmailMantenedor());
			ExceptionHelper.addMsgIf(isEmailInvalido, mensagens, MensagensArquitetura.CAMPO_INVALIDO, "E-mail do Responsável");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getNomeResponsavelPolo()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome do Responsável");
			ExceptionHelper.addMsgIf(ValidatorUtil.isEmpty(polo.getTelefoneMantenedor()), mensagens, MensagensArquitetura.CAMPO_OBRIGATORIO, "Telefone do Responsável");
			Boolean isTelefoneInvalido = ValidatorUtil.isNotEmpty(polo.getTelefoneMantenedor()) && polo.getTelefoneMantenedor().length() < 14;
			ExceptionHelper.addMsgIf(isTelefoneInvalido, mensagens, MensagensArquitetura.CAMPO_INVALIDO, "Telefone do Responsável");
		}
		ExceptionHelper.throwIfNotEmpty(mensagens);
		
		validarPropostaJaAdicionada(polo, propostasAdicionadas, isUsaPoloSisuab);
	}

	private void validarPropostaJaAdicionada(PropostaPolo polo, List<PropostaPolo> propostasAdicionadas,
			boolean isUsaPoloSisuab) throws NegocioException {
		boolean isPropostaJaAdicionada = false;
		if (propostasAdicionadas != null) {
			for (PropostaPolo poloAdicionado : propostasAdicionadas) {
				if (isUsaPoloSisuab && polo.getIdPoloSisuab() == poloAdicionado.getIdPoloSisuab()
						|| !isUsaPoloSisuab && poloAdicionado.getMunicipio() != null 
						   && polo.getMunicipio().getId() == poloAdicionado.getMunicipio().getId()
						   && polo.getBairro().equalsIgnoreCase(poloAdicionado.getBairro())
						   && polo.getDescricaoTipoPolo().equalsIgnoreCase(poloAdicionado.getDescricaoTipoPolo())) {
					isPropostaJaAdicionada = true;
					break;
				}
			}
		}
		ExceptionHelper.throwIf(isPropostaJaAdicionada, "Já existe um polo adicionado com a configuração informada.");
	}

	private void validarPropostaExistente(PropostaPrograma proposta, ListaMensagens mensagens, boolean lancaExcecao) throws NegocioException {
		boolean isPropostaExistente = ValidatorUtil.isNotEmpty(proposta)
				&& ValidatorUtil.isNotEmpty(proposta.getId());
		
		if (lancaExcecao) {
			ExceptionHelper.throwIf(!isPropostaExistente, "Proposta não informada.");
		} else {
			ExceptionHelper.addMsgIf(!isPropostaExistente, mensagens, "Proposta não informada.");
		}
	}

	public List<PoloSisuabDTO> findPolosSisuabPorMunicipio(long idMunicipio) {
		return propostaPoloDao.findPolosSisuabPorMunicipio(idMunicipio);
	}

	public List<PropostaPolo> findPolosDeProposta(PropostaPrograma proposta) {
		return propostaPoloDao.findByProposta(proposta);
	}

	public List<String> findTiposDePoloSisuab() {
		return propostaPoloDao.findTiposPolo();
	}

	public PoloSisuabDTO findPoloSisuabPorId(long idPoloSisuab) {
		return propostaPoloDao.findPoloSisuabPorId(idPoloSisuab);
	}

}
