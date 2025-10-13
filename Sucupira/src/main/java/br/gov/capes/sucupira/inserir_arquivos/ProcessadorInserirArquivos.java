package br.gov.capes.sucupira.inserir_arquivos;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.apache.commons.io.FileUtils;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorInserirArquivos extends ProcessadorSucupira {

	@Inject
	private EnvioArquivoService service;

	private String ids;

	public String cadastrarDocumentos(List<ArquivoDto> arquivos) throws DAOException {
		ids = "";

		for (ArquivoDto sd : arquivos) {
			if (ValidatorUtil.isEmpty(sd)) {
				long idDocumento = service.inserirArquivo(sd.getArquivo(),
						sd.getIdPessoa(),
						sd.getNomePessoa(),
						sd.getIdTipoDoc());

				ids += ids.isEmpty() ? sd.getArquivo().getNome() + ": " + idDocumento : "\r\n" + sd.getArquivo().getNome() + ": " +idDocumento;

			}
		}

		return ids;
	}

	@Asynchronous
	public Future<SucupiraTempFile> realizarDownloadArquivos(List<Long> idsDocumentos) throws ServicoDocumentosException, IOException, InterruptedException {

		SucupiraTempFile retorno = new SucupiraTempFile();	

		FileOutputStream fos = new FileOutputStream(retorno);
		try(ZipOutputStream zos = new ZipOutputStream(fos)){

			byte[] buffer = new byte[1024];

			List<String> arquivos = new ArrayList<>();

			int j = 1;
			int qtdDocs = 0;

			for(long i : idsDocumentos) {


				Map<String, Object> map = service.infoArquivo(i);

				System.out.println("Recuperando o arquivo de numero: " + j++);

				String nome = (String)map.get("nome");

				if(arquivos.contains(nome)) {
					nome = j + "_" + nome;
					arquivos.add(nome);
				} else arquivos.add(nome);

				File file = new File(nome + (String)map.get("contentType"));

				ZipEntry ze= new ZipEntry(nome);
				zos.putNextEntry(ze);

				FileUtils.copyInputStreamToFile(service.recuperaArquivo(i), file);
				try(FileInputStream in = new FileInputStream(file)){
					qtdDocs++;

					int len;
					while ((len = in.read(buffer)) > 0) {
						zos.write(buffer, 0, len);
					}
				}
				if(qtdDocs == 100){
					Thread.sleep(20000);
					qtdDocs = 0;
				}

			}

			zos.closeEntry();
			zos.finish();
		}

		fos.close();


		return new AsyncResult<SucupiraTempFile>(retorno);
	}

}
