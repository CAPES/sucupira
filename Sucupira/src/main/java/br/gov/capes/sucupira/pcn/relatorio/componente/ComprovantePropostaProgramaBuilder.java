package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

public class ComprovantePropostaProgramaBuilder extends AbstractComponentSucupiraReport {
	
	private PropostaPrograma propostaPrograma;

	
	public ComprovantePropostaProgramaBuilder(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {

		setDocument(report);
		
		String dataSit 	= ValidatorUtil.isNotEmpty(propostaPrograma.getSituacao().getDataCadastro()) 		? StringUtil.formataData(propostaPrograma.getSituacao().getDataCadastro()) : "-";
		String nomeProreitor = propostaPrograma.getSituacao().getPessoa()!=null ? propostaPrograma.getSituacao().getPessoa().getNmPessoa() : "";
		String numAno 	= ValidatorUtil.isNotEmpty(propostaPrograma.getNumeroAno()) 	? propostaPrograma.getNumeroAno() : "-";
		String justificativaProReitor = "-";
		
		addTituloSecao("Comprovante de Homologação");
		
		
		if(ValidatorUtil.isNotEmpty(propostaPrograma.getSituacao()) && propostaPrograma.getInstituicoes() !=null) {
			PropostaInstituicaoEnsino propostaIes = propostaPrograma.getInstituicoes().get(0);
			List<PropostaSituacao> historico = new ArrayList<PropostaSituacao>();
			try {
				historico = propostaIes.getProposta().getHistorico();
			}catch (Exception e) {
				historico = propostaPrograma.getHistorico();
			}
			
			for (PropostaSituacao situacao : historico ) {
				if(propostaIes.getProposta().getId()==propostaPrograma.getId() && situacao.getTipo().getId() == TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA ) {
					justificativaProReitor = situacao.getDescricao();	
					nomeProreitor = situacao.getPessoa().getNmPessoa();
					break;
				}				
			}
		} 
		
		String parecer = "";
		if(ValidatorUtil.isEmpty(justificativaProReitor))
			parecer = ".";
		else
			parecer = " com o seguinte parecer.";
		
		addTexto("Esse comprovante é referente a homologação de um pedido de reconsideração da proposta "+numAno+", foi homologado pelo pró-reitor "+nomeProreitor+" responsável pela homologação na data "+dataSit+parecer);
		addTexto("Justificativa:\n");
		addTexto(justificativaProReitor);
		addTexto("Arquivos anexados:\n");
		if(propostaPrograma.getReconsideracao() != null && ValidatorUtil.isNotEmpty(propostaPrograma.getReconsideracao().getDocumentos())) {
			for (ReconsideracaoDocumento documento : propostaPrograma.getReconsideracao().getDocumentos()) {
				addTexto(documento.getArquivo().getNome());
			}
		}else {
			addTexto("Não existem arquivos anexados.");
		}
		
	}

}
