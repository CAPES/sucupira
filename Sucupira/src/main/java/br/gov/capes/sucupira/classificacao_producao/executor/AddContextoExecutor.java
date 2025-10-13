package br.gov.capes.sucupira.classificacao_producao.executor;

import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;

public class AddContextoExecutor implements Runnable {

	private long programaId;
	private long iesId;
	private List<Integer> anos;
	private AddContextoObserver observer;
	
	@Inject
	private AddContextoDao daoAddContexto;

	@Inject
	protected BoundRequestContext context;
	
	@Override
	public void run() {
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			
			context.associate(map);
			context.activate();
			List<AddContexto> allContexto = daoAddContexto.findByProgramaInstituicaoAnoBase(programaId,iesId,anos);
			
			if (observer == null)
				observer = new AddContextoObserver();
			
			observer.setAllContexto(allContexto);
		}finally{
			
			context.invalidate();
			context.deactivate();
			context.dissociate(map);
			if(observer != null) {
			observer.setCargaContextoFinalizada(true);
			}
		}
	}

	public long getProgramaId() {
		return programaId;
	}

	public void setProgramaId(long programaId) {
		this.programaId = programaId;
	}

	public long getIesId() {
		return iesId;
	}

	public void setIesId(long iesId) {
		this.iesId = iesId;
	}

	public List<Integer> getAnos() {
		return anos;
	}

	public void setAnos(List<Integer> anos) {
		this.anos = anos;
	}

	public AddContextoObserver getObserver() {
		return observer;
	}

	public void setObserver(AddContextoObserver observer) {
		this.observer = observer;
	}
	
}