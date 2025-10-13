package br.gov.capes.sucupirabase.mensagem.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.mensagem.dao.MensagemTipoPapelDao;
import br.gov.capes.sucupirabase.mensagem.dominio.Mensagem;

@Named
@RequestScoped
public class ConsumidorMensagemMBean extends SucupiraMBean {

	public ConsumidorMensagemMBean() {
	}
	
	/**
	 * Consumidor responsável por verificar o Módulo que o usuário se encontra e verificar 
	 * se tem mensagem cadastradas vigentes para o mesmo
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public List<Mensagem> getMensagemInternaPerfilAtiva() throws DAOException, ConfiguracaoAmbienteException {
		List<Mensagem> listaMensagemInterna = new ArrayList<Mensagem>();
		List<Long> tipoPapel = new ArrayList<Long>();
		
		/* Como não existe Papel CTC, é utilizado o Tipo Papel Representante Área para referenciar o mesmo. */
		if(isModuloCTC())
			tipoPapel.add(TipoPapelPessoa.REPRESENTANTE_AREA);
		else if (isModuloConsultor())
			tipoPapel.add(TipoPapelPessoa.CONSULTOR);
		else if (isModuloAgenciaFomento())
			tipoPapel.add(TipoPapelPessoa.TIPO_AGENCIA_FOMENTO);
		else if (isModuloProReitor())
			tipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
		else if (isPortalGestorCapes())
			tipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_GESTOR_CAPES);
		else if (isModuloCoordenadorArea())
			tipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_AREA);
		else if (isModuloCoordenadorPrograma())
			tipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
		
		if (ValidatorUtil.isNotEmpty(tipoPapel) && ValidatorUtil.isEmpty(getUsuarioLogado().getSecretario())) {
			Long idIesProReitor = getUsuarioLogado().getProReitor() != null && isModuloProReitor() ? getUsuarioLogado().getProReitor().getIesAtual().getId() : null;
			Long programaCoordenador = getUsuarioLogado().getCoordenador() != null && isModuloCoordenadorPrograma() ? getUsuarioLogado().getPrograma().getId() : null;
			Long areaCoordenador = getUsuarioLogado().getCoordenadorArea() != null && isModuloCoordenadorArea() ? getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId() : null;
			
			listaMensagemInterna = getDao(MensagemTipoPapelDao.class).findMensagensAtualByTipoPapelRestricoes(tipoPapel.get(0), idIesProReitor, programaCoordenador, areaCoordenador);
		}

		return listaMensagemInterna;
	}
}