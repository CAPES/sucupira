package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.Date;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.IPessoaCategoriaMembro;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;

/**
 * Helper para entidades comuns ao coleta
 * @author Jusabe Samuel
 *
 */
public class ColetaHelper {
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private ParticipanteExternoDao participanteExternoDao;

	@Inject
	private PosDocDao posDocDao;

	@Inject
	private EgressoDao egressoDao;
	
	@Inject
	private PosDocVinculoDao posDocVinculoDao;
	
	/**
	 * Verifica se o período informado encontra-se de acordo com a vigência do programa
	 * @param pessoaCategoriaMembro
	 * @param dataInicio
	 * @param dataFim
	 * @return
	 */
	public boolean isPeriodoContidoVigenciaPrograma(IPessoaCategoriaMembro pessoaCategoriaMembro, final Date dataInicio, final Date dataFim){
		boolean contido = false;
		
		if(pessoaCategoriaMembro instanceof Discente){
			List<Pair<Date, Date>> datasPrograma = discenteDao.findDatasNoProgramaOtimizado(pessoaCategoriaMembro.getId());
			Date dataConsiderada = dataFim != null ? (Date)dataFim.clone() : new Date();
			contido = PeriodoUtil.isInicioFimContidoPeriodos(datasPrograma, dataInicio, dataConsiderada);
			
			/*List<Pair<Date, Date>> datasInicioPrograma = discenteDao.findDatasNoPrograma(pessoaCategoriaMembro.getId(), CalendarUtil.getAno(dataInicio));
			contido = PeriodoUtil.isInicioFimContidoPeriodos(datasInicioPrograma, dataInicio, dataInicio);
			if(contido){
				Date dataConsiderada = dataFim != null ? (Date)dataFim.clone() : new Date();
				List<Pair<Date, Date>> datasFimPrograma = discenteDao.findDatasNoPrograma(pessoaCategoriaMembro.getId(), CalendarUtil.getAno(dataConsiderada));
				contido = PeriodoUtil.isInicioFimContidoPeriodos(datasFimPrograma, dataConsiderada, dataFim);
			}*/
			
		}else if(pessoaCategoriaMembro instanceof Docente){
			
			List<Pair<Date, Date>> datasPrograma = docenteDao.findDatasNoPrograma(pessoaCategoriaMembro.getId(), 0, 0);
			contido = PeriodoUtil.isInicioFimContidoPeriodos(datasPrograma, dataInicio, dataFim);
			
		}else if(pessoaCategoriaMembro instanceof ParticipanteProgramaIes){
			
			List<Pair<Date, Date>> datasPrograma = participanteExternoDao.findDatasNoPrograma(pessoaCategoriaMembro.getId(), 0, 0);
			contido = PeriodoUtil.isInicioFimContidoPeriodos(datasPrograma, dataInicio, dataFim);
			
		} else if (pessoaCategoriaMembro instanceof PosDoc) {
			List<Pair<Date, Date>> datasPrograma = posDocVinculoDao.findDatasNoPrograma(pessoaCategoriaMembro.getId());
			contido = PeriodoUtil.isInicioFimContidoPeriodos(datasPrograma, dataInicio, dataFim);
		} else if (pessoaCategoriaMembro instanceof Egresso) {
			contido = true;
		}
		
		return contido;
	}
	
	/**
	 * Verifica se uma pessoa existe em um determinado ano base
	 * @param pessoaMembro
	 * @param ano
	 * @return
	 */
	public boolean isExistePessoaAno(IPessoaCategoriaMembro pessoaMembro, int ano){

		if(pessoaMembro instanceof Discente){
			return discenteDao.isExisteDiscenteAno(pessoaMembro.getId(), ano);
		}else if(pessoaMembro instanceof Docente){
			return docenteDao.isExisteDocenteAno(pessoaMembro.getId(), ano);
		}else if(pessoaMembro instanceof ParticipanteProgramaIes) {
			return participanteExternoDao.isExisteParticipanteAno(pessoaMembro.getId(), ano);
		} else if (pessoaMembro instanceof PosDoc) {
            return ValidatorUtil.isNotEmpty(posDocDao.findPosDoc(ano, pessoaMembro.getId(), null, null, null, null, null)) ? true : false;
        } else  if(pessoaMembro instanceof Egresso) { 
            return true;
        }
		return false;
	}

}
