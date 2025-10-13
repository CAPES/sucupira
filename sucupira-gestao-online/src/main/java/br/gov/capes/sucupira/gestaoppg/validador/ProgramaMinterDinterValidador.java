package br.gov.capes.sucupira.gestaoppg.validador;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDetalhamento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;

@Named
public class ProgramaMinterDinterValidador implements Serializable{

	@Inject
	private ArquivoMBean arquivoMBean;
	
	@Inject
	private ProgramaMinterDinterDao dao;
	
	public ListaMensagens validaDadosProjetoMinterDinter(ProgramaMinterDinter obj) {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getTipoPrograma(), "Tipo do Projeto", lista);
		ValidatorUtil.validateRequired(obj.getIesMantenedora(), "Instituição Promotora", lista);
		ValidatorUtil.validateRequired(obj.getPrograma(), "Programa", lista);
		ValidatorUtil.validateRequired(obj.getInstituicoes(), "Instituição Receptora", lista);
		ValidatorUtil.validateRequired(obj.getCodigoProposta(), "Número da Projeto", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getCodigoProposta(), 15, "Número da Projeto", lista);
		
		if (ValidatorUtil.isNotEmpty(obj.getInicio()))
			ValidatorUtil.validateCampoDate(obj.getInicio(), "Início da Vigência", lista);
		if (ValidatorUtil.isNotEmpty(obj.getFim()))
			ValidatorUtil.validateCampoDate(obj.getFim(), "Fim da Vigência", lista);
		
		if (ValidatorUtil.isNotEmpty(obj.getInicio()) && ValidatorUtil.isNotEmpty(obj.getFim()))
			ValidatorUtil.validaOrdemTemporalDatas(obj.getInicio(), obj.getFim(), true, "Período de Vigência", lista);
		
		return lista;
		
	}
	
	public ListaMensagens validaDadosCoordenadorPromotor(MinterDinterCoordenadorPromotor coordenador) {
		ListaMensagens lista = new ListaMensagens();
		
		if (coordenador == null)
			lista.addErro("Coordenador do Projeto na Instituição Promotora: Preenchimento obrigatório.");
		
		if (ValidatorUtil.isEmpty(coordenador.getCoordenador()))
			lista.addErro("É necessário selecionar um Coordenador para a Instituição Promotora.");
		
		return lista;
	}
	
	public ListaMensagens validaDadosInstituicaoReceptora(ProgramaMinterDinter obj) {
		ListaMensagens lista = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(obj.getInstituicoes())) {
			lista.addErro("Não foram associadas instituições de ensino receptoras do projeto.");
		} else {
			
			List<Long> listaIds = new ArrayList<Long>();
			for (MinterDinterInstituicao iesMinterDinter : obj.getInstituicoes())
				listaIds.add(iesMinterDinter.getInstituicao().getId());
			
			if(dao.existePrograma(obj.getId(), obj.getProgramaIes().getId(), listaIds, new Long(obj.getTipoPrograma().getId()).intValue(),obj.getCodigoProposta()))
				lista.addErro("O programa informado já está associado às instituições de ensino informadas.");
			
			for (MinterDinterInstituicao minterDinterInstituicao : obj.getInstituicoes()) {
				if (minterDinterInstituicao.getInstituicao().getId() == obj.getIesMantenedora().getId())
					lista.addErro("A instituição receptora deve ser diferente da instituição mantenedora.");
				else
					lista.addAll(validaInstituicaoReceptora(minterDinterInstituicao, minterDinterInstituicao.getCoordenadorAtual()));
			}
		}
		
		return lista;	
	}
	
	public ListaMensagens validaInstituicaoReceptora(MinterDinterInstituicao minterDinterInstituicao, MinterDinterCoordenadorReceptor coordenador) {
		ListaMensagens errosReceptora = new ListaMensagens();
		
		if (minterDinterInstituicao == null)
			errosReceptora.addErro("Dados obrigatórios da instituição receptora não foram preenchidos.");
		else if (ValidatorUtil.isEmpty(minterDinterInstituicao.getInstituicao())) 
			errosReceptora.addErro("Instituição Receptora: Preenchimento obrigatório.");
		else {
			if (coordenador == null)
				errosReceptora.addErro("Coordenador do Projeto na Instituição Receptora '"+minterDinterInstituicao.getInstituicao().getNmPessoa()+"' deve ser de preenchimento obrigatório.");
			else {
				
				if (coordenador.getCoordenador() == null)
					errosReceptora.addErro("É necessário selecionar um Coordenador para a Instituição Receptora '"+minterDinterInstituicao.getInstituicao().getNmPessoa()+"'.");
				else {
				
					if (ValidatorUtil.isEmpty(coordenador.getCoordenador())) {
						if (ValidatorUtil.isEmpty(coordenador.getCoordenador().getNmPessoa())
							|| ValidatorUtil.isEmpty(coordenador.getCoordenador().getPais())
							|| ValidatorUtil.isEmpty(coordenador.getCoordenador().getDtNascimento())
							|| ValidatorUtil.isEmpty(coordenador.getCoordenador().getTpGenero())
							|| ValidatorUtil.isEmpty(coordenador.getCoordenador().getNomesAbreviados()))
							errosReceptora.addErro("Dados obrigatórios do coordenador na intituição receptora '"+minterDinterInstituicao.getInstituicao().getNmPessoa()+"' não foram preenchidos.");
					
						if (coordenador.getCoordenador().getIdentificadorRegistrado() != null) {
							if (ValidatorUtil.isEmpty(coordenador.getCoordenador().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())
								|| ValidatorUtil.isEmpty(coordenador.getCoordenador().getIdentificadorRegistrado().getPaisExpedidor())
								|| ValidatorUtil.isEmpty(coordenador.getCoordenador().getIdentificadorRegistrado().getTipoIdentificadorRegistrado()))
								errosReceptora.addErro("Dados obrigatórios do coordenador na intituição receptora '"+minterDinterInstituicao.getInstituicao().getNmPessoa()+"' não foram preenchidos.");
						} else
							errosReceptora.addErro("Dados obrigatórios do coordenador na intituição receptora '"+minterDinterInstituicao.getInstituicao().getNmPessoa()+"' não foram preenchidos.");
					}
					
					if(coordenador.getCoordenador().getCorreioEletronico() == null)
						errosReceptora.addErro("E-mail: Campo de preenchimento obrigatório.");
					else
						ValidatorUtil.validateEmail(coordenador.getCoordenador().getCorreioEletronico().getDsCorreioEletronico(), errosReceptora);
					
					if(ValidatorUtil.isEmpty(coordenador.getCoordenador().getNomesAbreviados()))
						errosReceptora.addErro("Abreviatura: É necessário adicionar uma abreviatura.");
				}
				
			}
		}
		return errosReceptora;
	}
	
	public ListaMensagens validaDadosDocumentos(ProgramaMinterDinter obj) {
		ListaMensagens lista = new ListaMensagens();
		
		if (ValidatorUtil.isNotEmpty(obj.getDocumentos())) {
			for (MinterDinterDocumento minterDinterDoc : obj.getDocumentos()) {
				lista.addAll(validaDocumento(minterDinterDoc));
			}
		}
		
		return lista;	
	}

    public ListaMensagens validaInsercaoDocumento(UploadedFile uploaded, List<MinterDinterDocumento> documentos) {
        ListaMensagens lista = new ListaMensagens();
        try {

            if (uploaded != null) {
                Arquivo arquivo = new Arquivo(uploaded);
                if (arquivo.getTamanho() > ArquivoUtil.mbyteToByte(10))
                    lista.addErro("Não é possível enviar um arquivo cujo tamanho seja superior a 10 MB.");

                if (!Arrays.asList("doc", "docx", "odt", "pdf", "jpeg", "jpg", "png", "gif", "bmp", "xls", "xlsx").contains(arquivo.getExtensao().toLowerCase()))
                    lista.addErro("Não é possível anexar o arquivo. Extensão inválida.");

                for (MinterDinterDocumento doc : documentos) {
                    if (doc.getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())) {
                        lista.addErro("O documento de nome '" + arquivo.getNome() + "' já foi anexado.");
                    }
                }
            } else {
                lista.addErro("É necessário informar um arquivo válido ao tentar anexar.");
            }
            return lista;
        } catch (Exception ex) {
            lista.addErro("Ocorreu um problema ao anexar o arquivo");
        }
        return lista;
    }
	
	private ListaMensagens validaDocumento(MinterDinterDocumento documento) {
		ListaMensagens lista = new ListaMensagens();
		
		if (documento.getIdDocumento() == 0) {
			
			if (documento.getArquivo() != null) {
				if(documento.getArquivo().getTamanho() > 5242880)		
					lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 5MB");
				
				try {
					if(!arquivoMBean.existeExtensaoArquivo(documento.getArquivo()))
						lista.addErro("Não é possível anexar um arquivo com extensão ." + documento.getArquivo().getExtensao());
					
				} catch (ServicoDocumentosException e) {
					lista.addErro("Ocorreu um erro ao verificar informações sobre o arquivo anexado.");
				}
			} else {
				lista.addErro("É necessário informar um arquivo válido ao tentar anexar.");
			}
		}
			
		return lista;
	}
	
	public ListaMensagens validaDadosDetalhamento(MinterDinterDetalhamento detalhamento) {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(detalhamento.getNumeroVagasPrevisto(), "Número de Vagas Previsto", lista);
		ValidatorUtil.validateRequired(detalhamento.getMunicipio(), "Local de Execução do Projeto", lista);
		
		if (ValidatorUtil.validateRequired(detalhamento.getPlanoAcademico(), "Plano Acadêmico", lista))
			ValidatorUtil.validateMaxCaracteres(detalhamento.getPlanoAcademico(), 32000, "Plano Acadêmico", lista);
		
		if (ValidatorUtil.validateRequired(detalhamento.getInfraestrutura(), "Infraestrutura Disponível na Instituição Receptora", lista))
			ValidatorUtil.validateMaxCaracteres(detalhamento.getInfraestrutura(), 32000, "Infraestrutura Disponível na Instituição Receptora", lista);
		
		if (ValidatorUtil.validateRequired(detalhamento.getCronograma(), "Cronograma de Atividades", lista))
			ValidatorUtil.validateMaxCaracteres(detalhamento.getCronograma(), 32000, "Cronograma de Atividades", lista);
		
		//ValidatorUtil.validateCampoDate(detalhamento.getInicioPrevisto(), "Data de Início Previsto", lista);
		ValidatorUtil.validateCampoDate(detalhamento.getFimPrevisto(), "Data de Fim Previsto", lista);
		
		if (ValidatorUtil.isNotEmpty(detalhamento.getInicioPrevisto()) && ValidatorUtil.isNotEmpty(detalhamento.getFimPrevisto()))
			ValidatorUtil.validaOrdemTemporalDatas(detalhamento.getInicioPrevisto(), detalhamento.getFimPrevisto(), true, "Período de Vigência", lista);
		
		return lista;
	}
}
