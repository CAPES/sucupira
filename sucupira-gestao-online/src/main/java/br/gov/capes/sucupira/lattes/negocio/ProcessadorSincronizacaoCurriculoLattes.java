package br.gov.capes.sucupira.lattes.negocio;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import com.google.common.collect.Lists;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ServiceException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.lattes.dao.CurriculoDao;
import br.gov.capes.sucupira.lattes.dao.DocenteCurriculoDao;
import br.gov.capes.sucupira.lattes.dao.SituacaoImportacaoLattesDao;
import br.gov.capes.sucupira.lattes.dominio.CurriculoErroAtualizacao;
import br.gov.capes.sucupira.lattes.dominio.CurriculoLattes;
import br.gov.capes.sucupira.lattes.dominio.PessoaConsultaLattes;
import br.gov.capes.sucupira.lattes.dominio.SituacaoImportacaoLattes;
import br.gov.capes.sucupira.webservice.lattes.ServiceCurriculoLattes;
import br.gov.capes.sucupira.webservice.lattes.curriculo.WSCVLattesException;
import br.gov.capes.sucupira.webservice.lattes.dominio.CURRICULOVITAE;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar a sicronização dos Currículos Lattes da base do Sucupira de acordo com a base do CNPq.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorSincronizacaoCurriculoLattes extends ProcessadorSucupira{
	
	@Inject
	private ServiceCurriculoLattes serviceLattes;
	
	@Inject
	private ProcessadorCurriculoLattes processadorLattes;
	
	@Inject
	private ProcessadorSituacaoImportacaoLattes processadorSituacao;
	
	@Inject
	private ProcessadorLogErroLattes processadorLogErroLattes;
	
	@Inject
	private ProcessadorCurriculoErroAtualizacao processadorCurriculoErroAtualizacao;
	
	private SituacaoImportacaoLattes situacao;
	
	private UsuarioSucupira usuario;
	
	private Unmarshaller unmarshaller;
	
	public void atualizarCurriculosProgramaIes(ProgramaInstituicaoEnsino programaIes, PacoteAtualizacaoLattes pacote) throws Exception {
		try {
			setDadosPacotes(pacote);
			
			situacao = getSituacao(programaIes);
			
			atualizarSituacaoEmProcessamento(situacao, usuario);
			
			List<PessoaConsultaLattes> pessoasDocente = getDao(DocenteCurriculoDao.class).findAllPessoasDocentes(programaIes.getInstituicaoEnsino().getId(), programaIes.getPrograma().getId());
			
			executar(pessoasDocente, programaIes, usuario);
			
			atualizarSituacaoProcessado(situacao, usuario);
		} catch (Exception e) {
			enviarEmailErro(programaIes, null, e);
			atualizarSituacaoErro(situacao, usuario);
		}
	}
	
	public void atualizarCurriculosPessoas(List<PessoaConsultaLattes> pessoas, PacoteAtualizacaoLattes pacote) throws Exception {
		
		try {
			setDadosPacotes(pacote);
			
			executar(pessoas, null, usuario);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void setDadosPacotes(PacoteAtualizacaoLattes pacote){
		usuario = pacote.getUsuario();
		unmarshaller = pacote.getUnmarshaller();
		processadorLogErroLattes.setEmail(pacote.getEmailErro());
	}
	
	private void executar(List<PessoaConsultaLattes> pessoasDocente, ProgramaInstituicaoEnsino programaIes, UsuarioSucupira usuario) throws Exception{
		List<CurriculoLattes> novosCurriculos = new ArrayList<CurriculoLattes>();

		if(ValidatorUtil.isNotEmpty(pessoasDocente)){
			HashMap<Long, CurriculoLattes> mapaCurriculosDocentes = getMapaCurriculosDocentes(pessoasDocente);
			
			String xml = null;
			
			for(PessoaConsultaLattes pessoa : pessoasDocente){
				String motivo = CurriculoErroAtualizacao.ERRO_BUSCAR_IDENTIFICADOR;
				try {
					xml = null;
					 
					String idLattes = getIdentificadorLattes(pessoa);
										
					if(ValidatorUtil.isNotEmpty(idLattes)){
						CurriculoLattes curriculo = mapaCurriculosDocentes.get(pessoa.getId());
						motivo = CurriculoErroAtualizacao.VERIFICACAO_DATA;
						Date dataAtualNoLattes = getDataAtualNoLattes(idLattes);
						
						//Se dataAtualNoLattes é null, então o identificador lattes no banco está incorreto.
						if(ValidatorUtil.isEmpty(dataAtualNoLattes)){
							motivo = CurriculoErroAtualizacao.IDENTIFICADOR_INCORRETO;
							String idLattesCorreto = getIdentificadorLattes(pessoa.getCpf(), pessoa.getPassaporte());
							
							if(ValidatorUtil.isNotEmpty(idLattesCorreto)){
								String lattesCorreto = idLattesCorreto.trim();
								String lattesIncorreto = idLattes.trim();
								
								idLattes = lattesCorreto;
								dataAtualNoLattes = getDataAtualNoLattes(idLattes);
								
								if(!lattesCorreto.equals(lattesIncorreto))
									enviarEmailIdentificadorLattesIncorreto(pessoa, lattesIncorreto, lattesCorreto);
							}
						}
						
						if(ValidatorUtil.isNotEmpty(curriculo)){
							Date dataCurriculoSalvoBanco = CalendarUtil.descartarHoras(curriculo.getDataUltimaAtualizacaoCurriculo());
							
							if(!CalendarUtil.equals(dataAtualNoLattes, dataCurriculoSalvoBanco)){
								motivo = CurriculoErroAtualizacao.ATUALIZACAO_CURRICULO;
								xml = getXMLCurriculo(idLattes);
								
								if(isXMLValido(xml)){
									curriculo.setXmlCurriculo(xml.toString());
									curriculo.setDataUltimaAtualizacaoCurriculo(dataAtualNoLattes);
									curriculo.setDhUltimaAlteracao(new Date());
									processadorLattes.atualizar(curriculo, usuario);
								}
							}
						} else {
							motivo = CurriculoErroAtualizacao.VERIFICACAO_DATA;
							xml = getXMLCurriculo(idLattes);
							
							if(isXMLValido(xml)){
								CURRICULOVITAE curriculoVitae =  parseXMLToCURRICULOVITAE(xml);
								String nomesCitacao = curriculoVitae.getDADOSGERAIS().getNOMEEMCITACOESBIBLIOGRAFICAS();
								
								CurriculoLattes curriculoNovo = new CurriculoLattes();
								curriculoNovo.setIdPessoa(pessoa.getId());
								curriculoNovo.setXmlCurriculo(xml.toString());
								curriculoNovo.setGrafiaReferenciaBibliografica(nomesCitacao);
								curriculoNovo.setDataUltimaAtualizacaoCurriculo(dataAtualNoLattes);
								curriculoNovo.setDhUltimaAlteracao(new Date());
								curriculoNovo.setDsUsuarioUltimaAlteracao(usuario.getLogin());
								
								novosCurriculos.add(curriculoNovo);
								
								curriculoVitae = null;
								curriculoNovo = null;
							}
						}
						processadorCurriculoErroAtualizacao.remover(new PessoaFisica(pessoa.getId()));
						curriculo = null;
						xml = null;
					} else {
						motivo = CurriculoErroAtualizacao.SEM_IDENTIFICADOR;
						processadorCurriculoErroAtualizacao.cadastrar(new PessoaFisica(pessoa.getId()), usuario.getLogin(), motivo);
					}
				} catch (Exception e) {
					processadorCurriculoErroAtualizacao.cadastrar(new PessoaFisica(pessoa.getId()), usuario.getLogin(), motivo);
					if (programaIes != null)
						enviarEmailErro(programaIes, pessoa, e);
				}
			}
			
			if(ValidatorUtil.isNotEmpty(novosCurriculos))
				processadorLattes.cadastrar(novosCurriculos, usuario);
		}
	}
	
	public void atualizarCurriculo(Pessoa pessoaDocente, PacoteAtualizacaoLattes pacote, boolean lancarErro) throws Exception{
		setDadosPacotes(pacote);
		
		PessoaConsultaLattes pessoa = getDao(DocenteCurriculoDao.class).findByPessoa(pessoaDocente.getId());
		
		String idLattes = getIdentificadorLattes(pessoa);
		
		if(ValidatorUtil.isNotEmpty(idLattes)){
			CurriculoLattes curriculo = getDao(CurriculoDao.class).findCurriculoProjetadoByPessoa(pessoa.getId());
			Date dataAtualNoLattes = getDataAtualNoLattes(idLattes);
			
			//Se dataAtualNoLattes é null, então o identificador lattes no banco está incorreto.
			if(ValidatorUtil.isEmpty(dataAtualNoLattes)){
				String idLattesCorreto = getIdentificadorLattes(pessoa.getCpf(), pessoa.getPassaporte());
				
				if(ValidatorUtil.isNotEmpty(idLattesCorreto)){
					String lattesCorreto = idLattesCorreto.trim();
					String lattesIncorreto = idLattes.trim();
					
					idLattes = lattesCorreto;
					dataAtualNoLattes = getDataAtualNoLattes(idLattes);
					
					if(!lattesCorreto.equals(lattesIncorreto)) 
						enviarEmailIdentificadorLattesIncorreto(pessoa, lattesIncorreto, lattesCorreto);
				} else {
					processadorCurriculoErroAtualizacao.remover(new PessoaFisica(pessoa.getId()), CurriculoErroAtualizacao.ATUALIZACAO_CURRICULO);
					processadorCurriculoErroAtualizacao.cadastrar(new PessoaFisica(pessoa.getId()), getUsuarioLogado().getLogin(), CurriculoErroAtualizacao.IDENTIFICADOR_INCORRETO);
					throw new Exception(CurriculoErroAtualizacao.IDENTIFICADOR_INCORRETO);
				}
			}
			
			if(ValidatorUtil.isNotEmpty(curriculo)){
				long idErro = processadorCurriculoErroAtualizacao.cadastrar(new PessoaFisica(pessoa.getId()), getUsuarioLogado().getLogin(), CurriculoErroAtualizacao.ATUALIZACAO_CURRICULO);
				String xml = getXMLCurriculo(idLattes);
				if (idErro > 0)
					processadorCurriculoErroAtualizacao.remove(getGenericDao().findByPrimaryKey(CurriculoErroAtualizacao.class, idErro));
				
				if(isXMLValido(xml)){
					curriculo.setXmlCurriculo(xml.toString());
					curriculo.setDataUltimaAtualizacaoCurriculo(dataAtualNoLattes);
					curriculo.setDhUltimaAlteracao(new Date());
					processadorLattes.atualizar(curriculo, usuario);
				}
			} else {
				String xml = getXMLCurriculo(idLattes);
				
				if(isXMLValido(xml)){
					CURRICULOVITAE curriculoVitae =  parseXMLToCURRICULOVITAE(xml);
					String nomesCitacao = curriculoVitae.getDADOSGERAIS().getNOMEEMCITACOESBIBLIOGRAFICAS();
					
					CurriculoLattes curriculoNovo = new CurriculoLattes();
					curriculoNovo.setIdPessoa(pessoa.getId());
					curriculoNovo.setXmlCurriculo(xml.toString());
					curriculoNovo.setGrafiaReferenciaBibliografica(nomesCitacao);
					curriculoNovo.setDataUltimaAtualizacaoCurriculo(dataAtualNoLattes);
					curriculoNovo.setDhUltimaAlteracao(new Date());
					curriculoNovo.setDsUsuarioUltimaAlteracao(usuario.getLogin());
					
					processadorLattes.cadastrar(curriculoNovo, usuario);
				}
			}
		}else{
			processadorLogErroLattes.enviarEmailUsuarioSemIdentificadorLattes(pessoa);
			processadorCurriculoErroAtualizacao.cadastrar(new PessoaFisica(pessoa.getId()), getUsuarioLogado().getLogin(), CurriculoErroAtualizacao.SEM_IDENTIFICADOR);
			if (lancarErro)
				throw new Exception(CurriculoErroAtualizacao.SEM_IDENTIFICADOR);
		}
	}
	
	private HashMap<Long, CurriculoLattes> getMapaCurriculosDocentes(List<PessoaConsultaLattes> pessoasDocente){
		HashMap<Long, CurriculoLattes> mapaCurriculosDocentes = new HashMap<Long, CurriculoLattes>();
		
		if(ValidatorUtil.isNotEmpty(pessoasDocente)){
			List<Long> idsPessoa = new ArrayList<Long>();
			
			for(PessoaConsultaLattes p : pessoasDocente)
				idsPessoa.add(p.getId());
			
			List<List<Long>> partition = Lists.partition(CollectionUtil.toList(idsPessoa), 20000);
			
			for(List<Long> subList : partition)
				mapaCurriculosDocentes.putAll(getDao(CurriculoDao.class).getCurriculosByPessoas(subList));
		}
		
		return mapaCurriculosDocentes;
	}
	
	private String getIdentificadorLattes(PessoaConsultaLattes pessoa) throws NumberFormatException, ArqException{
		String idLattes = pessoa.getLattes();
		
		if(ValidatorUtil.isEmpty(idLattes))
			idLattes = getIdentificadorLattes(pessoa.getCpf(), pessoa.getPassaporte());
		
		if(!pessoa.isPossuiLattes() && ValidatorUtil.isNotEmpty(idLattes))
			processadorLattes.cadastrarAssociacaoPessoaCNPQ(pessoa.getId(), Long.valueOf(idLattes), usuario);
		
		return idLattes;
	}
	
	private String getIdentificadorLattes(String cpf, String passaporte) throws NumberFormatException, ArqException{
		String idLattes = new String();
		
		if(ValidatorUtil.isNotEmpty(cpf))
			idLattes = serviceLattes.getService().getIdentificadorCNPq(cpf);
		
		if(ValidatorUtil.isEmpty(idLattes) && ValidatorUtil.isNotEmpty(passaporte))
			idLattes = serviceLattes.getService().getIdentificadorCNPq(passaporte);
		
		return idLattes;
	}
	
	private Date getDataAtualNoLattes(String idLattes) throws ServiceException, WSCVLattesException, ParserConfigurationException, SAXException, IOException{
		Date dataAtualNoLattes = serviceLattes.getServiceExtracaoLattes().getDataAtualizacao(idLattes);
		
		if(dataAtualNoLattes != null)
			dataAtualNoLattes = CalendarUtil.descartarHoras(dataAtualNoLattes);
		
		return dataAtualNoLattes;
	}
	
	private String getXMLCurriculo(String idLattes) throws Exception{
		try {
			return serviceLattes.getServiceExtracaoLattes().getXMLCurriculoCompleto(idLattes);
		} catch (OutOfMemoryError e) {
			return null;
		}
	}
	
	private boolean isXMLValido(String xml){
		return ValidatorUtil.isNotEmpty(xml) && ValidatorUtil.isNotEmpty(xml.toString());
	}
	
	private CURRICULOVITAE parseXMLToCURRICULOVITAE(String xml) throws UnsupportedEncodingException, JAXBException{
		if(isXMLValido(xml))
			return (CURRICULOVITAE) getUnmarshaller().unmarshal(new ByteArrayInputStream(xml.getBytes("ISO-8859-1")));
		else
			return null;
	}
	
	private Unmarshaller getUnmarshaller() throws JAXBException{
		if(unmarshaller == null){
			JAXBContext jc = JAXBContext.newInstance("br.gov.capes.sucupira.webservice.lattes.dominio");
			unmarshaller = jc.createUnmarshaller();
		}
		
		return unmarshaller;
	}
	
	private SituacaoImportacaoLattes getSituacao(ProgramaInstituicaoEnsino programaIes){
		SituacaoImportacaoLattes situacao = getDao(SituacaoImportacaoLattesDao.class).findByProgramaIes(programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId());
		
		if(ValidatorUtil.isEmpty(situacao)){
			situacao = new SituacaoImportacaoLattes();
			situacao.inicializaDados();
			situacao.setPrograma(programaIes.getPrograma());
			situacao.setIes(programaIes.getInstituicaoEnsino());
		}
		
		return situacao;
	}
	
	private void atualizarSituacaoEmProcessamento(SituacaoImportacaoLattes situacao, UsuarioSucupira usuario) throws Exception {
		processadorSituacao.atualizaSituacaoEmProcessamento(situacao, usuario);
	}
	
	private void atualizarSituacaoProcessado(SituacaoImportacaoLattes situacao, UsuarioSucupira usuario) throws Exception {
		processadorSituacao.atualizaSituacaoProcessado(situacao, usuario);
	}
	
	private void atualizarSituacaoErro(SituacaoImportacaoLattes situacao, UsuarioSucupira usuario) throws Exception {
		processadorSituacao.atualizaSituacaoErro(situacao, usuario);
	}
	
	private void enviarEmailErro(ProgramaInstituicaoEnsino programaIes, PessoaConsultaLattes pessoa, Exception e){
		processadorLogErroLattes.enviarEmailErro(programaIes, pessoa, e);
	}
	
	private void enviarEmailIdentificadorLattesIncorreto(PessoaConsultaLattes pessoa, String idLattesErrado, String idLattesCorreto) {
		processadorLogErroLattes.enviarEmailIdentificadorLattesIncorreto(pessoa, idLattesErrado, idLattesCorreto);
	}
	
}