package br.gov.capes.sucupira.qualis.service.cliente;

import java.util.ArrayList;
import java.util.List;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.service.dto.ClassificacaoVeiculoDTO;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class ClienteQualisPeriodicos {
	
	private static String SERVICE_CLASSIFICACOES = "http://localhost:8080/Sucupira/rest/qualis/periodicos/classificacoes/producoes";
	
	public static List<Long> getProducoes(){
		List<Long> idsProducao = new ArrayList<Long>();
		
		idsProducao.add((long) 17390);
		idsProducao.add((long) 183477);
		
		return idsProducao;
	}
	
	public static void getClassificacoesByProducoes(){
		List<Long> producoesDto = getProducoes();
		
		Client cliente = ClientBuilder.newBuilder().build();
        WebTarget target = cliente.target(SERVICE_CLASSIFICACOES);
        Response response = target.request(MediaType.APPLICATION_JSON).post(Entity.entity(producoesDto, MediaType.APPLICATION_JSON));
        
        List<ClassificacaoVeiculoDTO> classificacoes = response.readEntity(new GenericType<List<ClassificacaoVeiculoDTO>>() {});
        
        if(ValidatorUtil.isNotEmpty(classificacoes))
	        for(ClassificacaoVeiculoDTO c : classificacoes)
				System.out.println(c.toString());
	}

}