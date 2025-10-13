package br.gov.capes.cadastropessoas.servicos.dnit;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URL;

import com.google.gson.Gson;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;

/**
 * A classe tem por finalidade realizar uma consulta do endereco no
 * servico privado do DNIT
 * 
 * @author Marconde
 * 
 */
public class ServicoConsultaDnit implements Serializable {
		
	private static final long serialVersionUID = 1L;      
	
	/**
	 * Método responsável pela consulta de dados do endereço no serviço do DNIT
	 * 
	 * @param cep
	 * @param token
	 * @return Dnit
	 * @throws Exception
	 */
	public Dnit consultaCep(String cep, String token) throws Exception{
					
		String URL_BASE = ParametroHelper.getInstance().getParametro(ParametrosGerais.URL_DNIT_CEP);
		
		URL_BASE += "enderecos?cep=" + cep;			
		Dnit dnit = null;
		
		try {						
					
			String authHeaderValue = "Bearer " + new String(token);			
			HttpURLConnection con = (HttpURLConnection) new URL(URL_BASE).openConnection();
			
			con.setRequestMethod("GET");						
			con.setRequestProperty("Transfer-Encoding","chunked");
			con.setRequestProperty("Authorization", authHeaderValue);			
			con.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
			con.setRequestProperty("Referer", "http://instituicoes.des.capes.gov.br/cadastroinstituicao/");
			
			if (con.getResponseCode() == HttpURLConnection.HTTP_OK) { 
				
				String inputLine;
				StringBuffer response = new StringBuffer();
				BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
				
				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
					
				Gson gson = new Gson();				
				dnit = gson.fromJson(response.toString(), Dnit.class);
				
				in.close();
								
			} else {
				throw new Exception("Erro ao realizar a requisição GET.");
			}
			
		}catch (IOException ioe) {		
			throw new Exception("Erro durante a requisicao do endpoint ou durante o parser do JSON de resposta (Objeto resposta esta nulo).");
	    }
									
		return dnit;
	}
}
