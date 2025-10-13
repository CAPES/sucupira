package br.gov.capes.sucupirabase.mensagem.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupirabase.mensagem.dominio.MensagemTipoPapel;
import br.gov.capes.sucupirabase.mensagem.dominio.RestricaoMensagem;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por validar as regras de negócio de mensagem papel pessoa
 * 
 * @author gabrielAR
 *
 */
@Stateless
public class ProcessadorMensagemTipoPapel extends ProcessadorSucupira {
	
	@Inject
	ProcessadorMensagem processadorMensagem;
	
	public void validate(MensagemTipoPapel mTP) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (mTP == null)
			throw new NegocioException("Os dados da mensagem tipo papel não foram preenchidos.");
		
		if (ValidatorUtil.isEmpty(mTP.getTipoPapel())
				|| ValidatorUtil.isEmpty(mTP.getMensagem()))
			throw new NegocioException("Dados obrigatórios da mensagem tipo papel não foram preenchidos.");
				
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void cadastrar(List<MensagemTipoPapel> listaMTP) throws NegocioException, DAOException {
		
		if (ValidatorUtil.isEmpty(listaMTP))
			throw new NegocioException("É necessário selecionar pelo menos um tipo de papel");
		
		List<MensagemTipoPapel> listaMtpBanco = new ArrayList<>();
		List<MensagemTipoPapel> novosMtp = new ArrayList<>();
		List<MensagemTipoPapel> removidosMtp = new ArrayList<>();
		
		if (ValidatorUtil.isNotEmpty(listaMTP))
				listaMtpBanco = getGenericDao().findByField(MensagemTipoPapel.class, "mensagem.id", listaMTP.get(0).getMensagem().getId());
		
		for (MensagemTipoPapel mTP : listaMTP) {
			boolean novo = true;
			for (MensagemTipoPapel mtpBanco : listaMtpBanco) {
				if (mtpBanco.getTipoPapel().getId() == mTP.getTipoPapel().getId())
					novo = false;
			}
			if (novo) {
				validate(mTP);
				novosMtp.add(mTP);
			}
		}
		
		for (MensagemTipoPapel mtpBanco : listaMtpBanco) {
			boolean remover = true;
			for (MensagemTipoPapel mTP : listaMTP) {
				if (mTP.getTipoPapel().getId() == mtpBanco.getTipoPapel().getId())
					remover = false;
			}
			if (remover)
				removidosMtp.add(mtpBanco);
		}
		
		
		save(novosMtp);
		
		List<RestricaoMensagem> allRestricoes = new ArrayList<>();
		
		for (MensagemTipoPapel mtp : listaMTP) {
			for (RestricaoMensagem restricao : mtp.getRestricoes()) {
				restricao.setMensagemTipoPapel(mtp);
				allRestricoes.add(restricao);
			}
		}
		
		List<Long> idsListaMTP = new ArrayList<>();
		for (MensagemTipoPapel mtp : listaMtpBanco)
			idsListaMTP.add(mtp.getId());
		
		List<RestricaoMensagem> allRestricoesBanco = new ArrayList<>();
		if (ValidatorUtil.isNotEmpty(idsListaMTP))
			allRestricoesBanco = getGenericDao().findByField(RestricaoMensagem.class, "mensagemTipoPapel", idsListaMTP);
		
		List<RestricaoMensagem> restricoesAdicionadas = new ArrayList<>();
		List<RestricaoMensagem> restricoesRemovidas = new ArrayList<>();
		
		for (RestricaoMensagem resBanco : allRestricoesBanco) {
			boolean manter = false;
			for (RestricaoMensagem res : allRestricoes) {
				if ((res.getIdAreaCordenador() != null && resBanco.getIdAreaCordenador() != null && res.getIdAreaCordenador().equals(resBanco.getIdAreaCordenador())) || 
					(res.getIdIesProReitor() != null && resBanco.getIdIesProReitor() != null && res.getIdIesProReitor().equals(resBanco.getIdIesProReitor())) || 
					(res.getIdProgramaCoordenador() != null && resBanco.getIdProgramaCoordenador() != null && res.getIdProgramaCoordenador().equals(resBanco.getIdProgramaCoordenador())))
					manter = true;
			}
			
			if (!manter) {
				for (MensagemTipoPapel mtpRemovido : removidosMtp) {
					if (resBanco.getMensagemTipoPapel().getTipoPapel().getId() == mtpRemovido.getTipoPapel().getId()) {
						manter = true;
					}					
				}
			}
			
			if (!manter)
				restricoesRemovidas.add(resBanco);
		}
		
		for (RestricaoMensagem res : allRestricoes) {
			boolean nova = true;
			for (RestricaoMensagem resBanco : allRestricoesBanco) {
				if ((resBanco.getIdAreaCordenador() != null && res.getIdAreaCordenador() != null && res.getIdAreaCordenador().equals(resBanco.getIdAreaCordenador())) || 
					((res.getIdIesProReitor() != null && resBanco.getIdIesProReitor() != null) && res.getIdIesProReitor().equals(resBanco.getIdIesProReitor())) || 
					((res.getIdProgramaCoordenador() != null && resBanco.getIdProgramaCoordenador() != null) && res.getIdProgramaCoordenador().equals(resBanco.getIdProgramaCoordenador())))
					nova = false;
			}
			if (nova) {
				for (MensagemTipoPapel mtp : listaMtpBanco) {
					if (res.getMensagemTipoPapel().getTipoPapel().getId() == mtp.getTipoPapel().getId()) {
						res.setMensagemTipoPapel(mtp);
						break;
					}
				}
				restricoesAdicionadas.add(res);
			}
		}
		
		if (ValidatorUtil.isNotEmpty(restricoesAdicionadas))
			save(restricoesAdicionadas);
		if (ValidatorUtil.isNotEmpty(restricoesRemovidas))
			remove(restricoesRemovidas);
		if (ValidatorUtil.isNotEmpty(removidosMtp))
			excluir(removidosMtp);
	}
	
	public void excluir(List<MensagemTipoPapel> listaMTP) throws NegocioException, DAOException {
		
		List<Long> idsListaMTP = new ArrayList<>();
		for (MensagemTipoPapel mtp : listaMTP)
			idsListaMTP.add(mtp.getId());
		
		List<RestricaoMensagem> allRestricoesRemover = getGenericDao().findByField(RestricaoMensagem.class, "mensagemTipoPapel", idsListaMTP);
		
		if (ValidatorUtil.isNotEmpty(allRestricoesRemover))
			remove(allRestricoesRemover);
		
		remove(listaMTP);
	}

}