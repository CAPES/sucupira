/* Brisa - Sociedade para o Desenvolvimento da Tecnologia da Informaçao */
package br.gov.capes.arq.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import br.gov.capes.arq.exceptions.ArqException;

/**
 * This is an utility class to work with zip files. Basically has static methods
 * for compress, uncompress.
 *
 * @author Allan Wojcik
 * @date 10/09/2002
 *
 */
public class ZipUtil {
	
	/** Default buffer size is 4096 bytes. */
	public final static int BUFFER_SIZE = 4096;

	/**
	 * This will compress all files contained in directory passed in
	 * completePath parameter and the output is a zipped file specified by
	 * destiny parameter. Example: File dir = new File ("/home/claudio/dir");
	 * File zippedFile = new File ("/home/claudio/myZippedFile.zip");
	 * ZipHandler.compress (dir, zippedFile);
	 *
	 * @param completePath a directory complete path. All filed inside it will
	 *        be compressed.
	 * @param destiny a complete file name path. The zipped file name.
	 */
	@SuppressWarnings("finally")
	public boolean compress(File completePath, File destiny) {
		boolean ret = false;
		FileOutputStream fos = null;
		ZipOutputStream zos = null;

		try {
			File[] f = completePath.listFiles();
			fos = new FileOutputStream(destiny);
			zos = new ZipOutputStream(fos);

			for (int i = 0; i < f.length; i++) {
				if (!f[i].isDirectory()) {
					String fileName = f[i].getAbsolutePath();

					FileInputStream fis = null;
					BufferedInputStream bis = null;

					try {
						fis = new FileInputStream(fileName);
						bis = new BufferedInputStream(fis);

						ZipEntry ze = new ZipEntry(f[i].getName());
						zos.putNextEntry(ze);

						byte[] block = new byte[BUFFER_SIZE];
						int bytes_read = 0;

						while ((bytes_read = bis.read(block)) != -1) {
							zos.write(block, 0, bytes_read);
						}

						ret = true;
					} finally {
						zos.closeEntry();
						close(bis);
						close(fis);
					}
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			close(zos);
			close(fos);

			return ret;
		}
	}

	/**
	 * This will uncompress the file specified by zipFileName parameter and
	 * extract the files in tmp directory. Example: File zippedFile = new File
	 * ("/home/claudio/myZippedFile.zip"); ZipHandler.uncompress (zippedFile);
	 *
	 * @param zipFileName the zipped file.
	 */
	public void uncompress(File zipFileName) throws IOException {
		String fileName = zipFileName.getName().substring(0,zipFileName.getName().lastIndexOf('.'));
		
		File outputDir = new File(fileName);
		
		outputDir.mkdirs();
		
		uncompress(zipFileName, outputDir);
	}

	/**
	 * This will uncompress the file specified by zipFileName parameter and
	 * extract the files in tmp directory. Example: File zippedFile = new
	 * File("c:\\any\\directory\\myZippedFile.zip"); ZipHandler.uncompress
	 * (zippedFile);
	 *
	 * @param zipFileName the zipped file.
	 */
	public void uncompress(File zipFileName, File outputDir) throws IOException {
		ZipFile zf = null;
		InputStream in = null;
		BufferedInputStream bis = null;
		FileOutputStream fout = null;

		try {
			zf = new ZipFile(zipFileName);

			Enumeration entries = zf.entries();

			while (entries.hasMoreElements()) {
				ZipEntry ze = (ZipEntry) entries.nextElement();

				// this will get ONLY the file name, without the path.
				String entryName = new File(ze.getName()).getName();

				in = zf.getInputStream(ze);
				bis = new BufferedInputStream(in);
				fout = new FileOutputStream(new File(outputDir, entryName));

				int bytes_read = 0;
				byte[] block = new byte[BUFFER_SIZE];

				while ((bytes_read = bis.read(block)) != -1) {
					fout.write(block, 0, bytes_read);
				}
			}
		} finally {
			if (bis != null) {
				close(bis);
			}

			if (in != null) {
				close(in);
			}

			if (fout != null) {
				close(fout);
			}
		}
	}

	/**
	 * This will uncompress the file specified by zipFileName parameter and
	 * extract the files in tmp directory. Example: File zippedFile = new
	 * File("c:\\any\\directory\\myZippedFile.zip"); ZipHandler.uncompress
	 * (zippedFile);
	 *
	 * @param zipFileName the zipped file.
	 * @throws ArqException 
	 */
	public static boolean uncompress(InputStream in, File dirSaida) throws ArqException {
		String[] preservar = { "Não preservar ninguém" };
		return uncompress(in, dirSaida, preservar);
	}

	/**
	 * This will uncompress the file specified by zipFileName parameter and
	 * extract the files in tmp directory. Example: File zippedFile = new
	 * File("c:\\any\\directory\\myZippedFile.zip"); ZipHandler.uncompress
	 * (zippedFile);
	 *
	 * @param zipFileName the zipped file.
	 * @throws ArqException 
	 */
	public static boolean uncompress(InputStream in, File dirSaida, String[] preservar) throws ArqException {
		
		try {
			if ((!dirSaida.exists()) && (!dirSaida.mkdirs())) {
				throw new SecurityException(
						"Impossivel criar o diretorio de destino: "
								+ dirSaida.getName());
			}
			BufferedInputStream bfin = null;
			bfin = new BufferedInputStream(in);
			byte[] bTemp = new byte[2048];
			ZipInputStream zipin = null;
			try {
				zipin = new ZipInputStream(bfin);
				ZipEntry zipEnt = null;

				while ((zipEnt = zipin.getNextEntry()) != null) {
					FileOutputStream fos = null;
					BufferedOutputStream bfos = null;
					boolean extrai = true;
					try {
						if (!zipEnt.isDirectory()) {

							String stemp = zipEnt.getName();
							// Se a lista de exclusões for grande melhor usar
							// hashtable
							for (int excl = 0; excl < preservar.length; excl++)
								if (stemp.endsWith(preservar[excl])) {
									File aux = new File(dirSaida, stemp);
									if (aux.exists())
										extrai = false;
								}
							if (extrai) {
								File fTemp = new File(dirSaida, stemp);
								fTemp.getParentFile().mkdirs();

								fTemp.createNewFile();

								fos = new FileOutputStream(fTemp);
								bfos = new BufferedOutputStream(fos);
								int qtdDadosLidos;
								while ((qtdDadosLidos = zipin.read(bTemp)) > -1) {
									bfos.write(bTemp, 0, qtdDadosLidos);
								}
							}
						}

					} catch (Exception e) {
						System.out.println("Erro ao gerar estrutura COLETA: ");
						
						throw new ArqException(e);
					} finally {
						bTemp = new byte[2048];
						if (bfos != null) {
							bfos.close();
						}
						if (fos != null) {
							fos.close();
						}
						zipin.closeEntry();
					}
				}
			} finally {
				if (zipin != null) {
					zipin.close();
				}
				return true;
			}
		} catch (IOException ioe) {
			System.out.println("Erro ao gerar estrutura COLETA: ");
			throw new ArqException(ioe);
		}
	}

	private void close(InputStream in) {
		try {
			if (in != null) {
				in.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void close(OutputStream out) {
		try {
			if (out != null) {
				out.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
