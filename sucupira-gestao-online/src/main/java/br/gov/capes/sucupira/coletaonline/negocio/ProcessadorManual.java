package br.gov.capes.sucupira.coletaonline.negocio;

import java.io.IOException;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CoordenacaoAreaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Manual;
import br.gov.capes.sucupira.coletaonline.dominio.TipoManual;
import br.gov.capes.sucupira.coletaonline.dominio.VisualizacaoManual;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Rafael Santos
 *
 */
@Stateless
public class ProcessadorManual extends ProcessadorSucupira {
	
	/** Responsável pela manipulação de arquivos */
	@Inject
	private EnvioArquivoService service;
	
	public void cadastrar(Manual manual) throws ArqException, NegocioException, ServicoDocumentosException, IOException{
		validarCadastroManual(manual);
		
		if (ValidatorUtil.isEmpty(manual.getIdArquivo()))
			anexarArquivo(manual);
	
		if(manual.getId() == 0)
			enviarEmail(manual);
		
		saveOrUpdate(manual);
	}

	private void enviarEmail(Manual manual) {
		
		if(manual.getTipoManual().getId() == TipoManual.BOLETIM)
			enviarEmailsBoletins(manual);
		
		if(manual.getTipoManual().getId() == TipoManual.OFICIO)
		enviarEmailsOficios(manual);
	}

	private void enviarEmailsBoletins(Manual manual) {
		if (manual.isPortalCoordPpg()) {
			String intro = "Prezado(a) Coordenador(a) de Programa,<br><br>";
			String conteudo = "Um novo comunicado está disponível. Para visualizar o comunicado, acesse o caminho:<br>" +
			 "<b>Portal do Coordenador > Apoio ao preenchimento > Boletins";
			
			List<String> emails = getDao(CoordenadorProgramaDao.class).findEmailsAllCoordenadores();
			
			for (String e : emails) {
				enviarEmail(e, "Novo comunicado disponível", intro + conteudo);
			}		
		}
		
		if (manual.isPortalCoordArea()) {
			String intro = "Prezado(a) Coordenador(a) de Área,<br><br>";
			String conteudo = "Um novo comunicado está disponível. Para visualizar o comunicado, acesse o caminho:<br>" + 
					"<b>Portal do Coordenador de Área > Apoio ao preenchimento > Boletins";
			
			List<String> emails = getDao(CoordenacaoAreaDao.class).findEmailsAllCoordenadores();
			
			for (String e : emails) {
				enviarEmail(e, "Novo comunicado disponível", intro + conteudo);
			}		
		}
		
		if (manual.isPortalIes()) {
			String intro = "Prezado(a) Pró-reitor,<br><br>";
			String conteudo = "Um novo comunicado está disponível. Para visualizar o comunicado, acesse o caminho:<br>" + 
					"<b>Portal da Instituição de Ensino > Apoio ao preenchimento > Boletins";
			
			List<String> emails = getDao(ProReitorDao.class).findEmailsAllProReitores();
			
			for (String e : emails) {
				enviarEmail(e, "Novo comunicado disponível", intro + conteudo);
			}		
		}
	}
	
	private void enviarEmailsOficios(Manual manual) {
		if (manual.isPortalCoordPpg()) {
			String intro = "Prezado(a) Coordenador(a) de Programa,<br><br>";
			String conteudo = "Um novo comunicado está disponível. Para visualizar o comunicado, acesse o caminho:<br>" +
			 "<b>Portal do Coordenador > Apoio ao preenchimento > Ofícios";
			
			List<String> emails = getDao(CoordenadorProgramaDao.class).findEmailsAllCoordenadores();
			
			for (String e : emails) {
				enviarEmail(e, "Novo comunicado disponível", intro + conteudo);
			}		
		}
		
		if (manual.isPortalCoordArea()) {
			String intro = "Prezado(a) Coordenador(a) de Área,<br><br>";
			String conteudo = "Um novo comunicado está disponível. Para visualizar o comunicado, acesse o caminho:<br>" + 
					"<b>Portal do Coordenador de Área > Apoio ao preenchimento > Ofícios";
			
			List<String> emails = getDao(CoordenacaoAreaDao.class).findEmailsAllCoordenadores();
			
			for (String e : emails) {
				enviarEmail(e, "Novo comunicado disponível", intro + conteudo);
			}		
		}
		
		if (manual.isPortalIes()) {
			String intro = "Prezado(a) Pró-reitor,<br><br>";
			String conteudo = "Um novo comunicado está disponível. Para visualizar o comunicado, acesse o caminho:<br>" + 
					"<b>Portal da Instituição de Ensino > Apoio ao preenchimento > Ofícios";
			
			List<String> emails = getDao(ProReitorDao.class).findEmailsAllProReitores();
			
			for (String e : emails) {
				enviarEmail(e, "Novo comunicado disponível", intro + conteudo);
			}		
		}
	}
	
	public void validarCadastroManual(Manual manual) throws NegocioException {
		if (manual == null)
			throw new NegocioException("Dados do manual não foram preenchidos.");
		
		if (ValidatorUtil.isEmpty(manual.getDescricao()) && ValidatorUtil.isEmpty(manual.getTipoManual()) && ValidatorUtil.isEmpty(manual.getArquivo()) 
				&& ValidatorUtil.isEmpty(manual.getAnoManual()) && ValidatorUtil.isEmpty(manual.getPalavrasChave()))
			throw new NegocioException("Dados obrigatórios do manual não foram preenchidos.");
		
//		if (manual.getTipoManual().getId() != TipoManual.MANUAL_OUTROS) {
//			Manual manualBanco = manualDao.findUltimoManualByTipoManual(manual.getTipoManual().getId());
//			if (ValidatorUtil.isNotEmpty(manualBanco)) {
//				if (manualBanco.getId() != manual.getId())
//					throw new NegocioException("Já existe um manual desse tipo cadastrado na base de dados.");
//			}
//		}

	}
	
	public void removerManual(Manual manual) throws DAOException{
		remove(manual);
	}
	
	public void validarAnexarArquivo(Arquivo arquivo) throws NegocioException, ServicoDocumentosException, IOException {
		if(ValidatorUtil.isEmpty(arquivo))
			throw new NegocioException("Não é possivel criar um manual sem o arquivo anexado");
		
		if(arquivo.getTamanho() > Manual.TAMANHO_MAXIMO_ARQUIVO_BYTE)		
			throw new NegocioException("Não é possível enviar um arquivo cujo tamanho seja superior a 400 MB.");
		
		if(!Manual.EXTENSOES_COMPATIVEIS.contains(arquivo.getExtensao()))
			throw new NegocioException("Não é possível anexar este documento pois o mesmo possui extensão inválida.");		
	}

	/**
	 * Responsável por persistir um arquivo no banco de dados
	 * 
	 * @param manual
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws ServicoDocumentosException 
	 */
	private void anexarArquivo(Manual manual) throws DAOException,ArqException, ServicoDocumentosException, IOException{
		validarAnexarArquivo(manual.getArquivo());
			
		long idArquivo = service.inserirArquivo(manual.getArquivo(), getUsuarioLogado().getPessoaFisica().getId(), getUsuarioLogado().getPessoaFisica().getNmPessoa(), manual.getTipoManual().getId());
		
		manual.setIdArquivo(idArquivo);
	}

	public void inserirVisualizacaoArquivo(long idPessoa, long idArquivo) throws DAOException {
		
		if(ValidatorUtil.isNotEmpty(idPessoa) && ValidatorUtil.isNotEmpty(idArquivo)) {
			VisualizacaoManual c = new VisualizacaoManual();
			c.setIdDocumento(idArquivo);
			c.setIdPessoa(idPessoa);
			
			save(c);
		}
	}
}
