package br.gov.capes.sucupira.minter_dinter.solicitacao.helper;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.negocio.ProcessadorSolicitacaoMinterDinter;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

@Named
@RequestScoped
public class SolicitacaoProgramaMinterDinterHelper{

	public static final String TRANSACAO_SOLICITACAO = "coletaOnline_solicitarMinterDinterTurmaSede_gerenciar";
	
	public static final String TRANSACAO_AUTORIZACAO_HOMOLOGACAO = "coletaOnline_homologarMinterDinterTurmaSede_gerenciar";
	
	public SolicitacaoProgramaMinterDinterHelper() {
		
	}

	public boolean isAutorizadoSolicitacao(){
		return BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO_SOLICITACAO) 
				&& ParametroHelper.getInstance().getParametro(ParametrosGerais.HABILITAR_PCI).equals("true");
	}
	
	public boolean isAutorizadoAutorizacao(){
		return BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
	}
	
	public boolean isAutorizadoHomologacao(){
		return BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
	}
	
	public String getTextoAjudaAnexo(){
		return String.format(MensagemNegocioSolicitacaoMinterDinter.MSG013.getMensagem(),
				StringUtil.geraStringUnicaSeparadaPorVirgula(ProcessadorSolicitacaoMinterDinter.EXTENSAO_VALIDAS),
				ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB);
	}
	
	public boolean isPermiteAcessoGestor(int status){
		return status == StatusSolicitacao.AUTORIZADA;
	}
	
	public boolean isPermiteAcessoCoordenador(int status){
		return status == StatusSolicitacao.RETORNADA;
	}
	
	public boolean isPermiteAcessoProReitor(int status){
		return status == StatusSolicitacao.ENVIADA;
	}
}
