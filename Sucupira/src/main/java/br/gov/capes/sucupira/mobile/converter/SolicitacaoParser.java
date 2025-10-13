package br.gov.capes.sucupira.mobile.converter;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.mobile.dto.SolicitacaoDTO;

/**
 * Entidade responsável pela estrutra de entrada
 * 
 * @author Thiago Adelino
 *
 */
public class SolicitacaoParser {

	public static List<SolicitacaoDTO> solicitacoesToDTOs(List<SolicitacaoCoordenador> lista){
		
		if(!ValidatorUtil.isEmpty(lista)){
			List<SolicitacaoDTO> retorno = new ArrayList<SolicitacaoDTO>();
			for(SolicitacaoCoordenador sc: lista){
				retorno.add(solicitacaoToDTO(sc));
			}
			return retorno;
		}
		return null;
	}
	
	
	public static SolicitacaoDTO solicitacaoToDTO(SolicitacaoCoordenador sc){
		if(!ValidatorUtil.isEmpty(sc)){
			SolicitacaoDTO sDTO = new SolicitacaoDTO();
			sDTO.setIdSolicitacao(sc.getId());
			sDTO.setNomeInstituicaoEnsino(sc.getIes().getNmPessoa());
			sDTO.setNomePrograma(sc.getPrograma().getNome());
			sDTO.setDataSolicitacao(sc.getDataSolicitacao());
			sDTO.setNomeSituacao(sc.getSituacao().getDescricaoStatus());
			sDTO.setNomeModalidade(sc.getPrograma().getModalidade().getNome());
			return sDTO;
		}
		return null;
	}

}
