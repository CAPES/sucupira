package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.Date;
import java.util.List;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dominio.EstornoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorEstornoFichaDestaque extends ProcessadorSucupira {

    @Resource
    private UserTransaction userTransaction;

    private void atualizarSolicitacao(EstornoFichaDestaque estorno, UsuarioSucupira usuario, String situacao) throws DAOException {
        estorno.setSituacaoEstornoFicha(situacao);
        estorno.setDhUltimaAlteracao(new Date());
        estorno.setDsUsuarioUltimaAlteracao(usuario.getLogin());
        update(estorno);
    }

    public void estornar(EstornoFichaDestaque estorno, UsuarioSucupira usuario) throws DAOException {
        atualizarSolicitacao(estorno, usuario, EstornoFichaDestaque.ESTORNADA);
        FichaDestaquePreenchida ficha = estorno.getFichaDestaquePreenchida();
        ficha.setTipoSituacao(new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.ESTORNADA));
        update(ficha);
    }

    public void recusarEstorno(EstornoFichaDestaque estorno, UsuarioSucupira usuario) throws DAOException {
        atualizarSolicitacao(estorno, usuario, EstornoFichaDestaque.RECUSADA);
    }

    public void solicitarEstono(
            FichaDestaquePreenchida ficha,
            String motivoSolicitacao,
            UsuarioSucupira usuario
    ) throws DAOException, NegocioException, SecurityException, IllegalStateException {
        boolean solicitacaoCompleta = isFichaCompleta(ficha);
        if (!solicitacaoCompleta) {
            throw new NegocioException("Para solicitar o estorno da ficha, é necessário informar todos os campos obrigatórios");
        }

        EstornoFichaDestaque estorno = getGenericDao()
                .findByExactField(
                        EstornoFichaDestaque.class,
                        "fichaDestaquePreenchida.id",
                        ficha.getId()
                );

        if (estorno != null) {
            estorno.setMotivoSolicitacao(motivoSolicitacao);
            estorno.setDsUsuarioUltimaAlteracao(usuario.getLogin());
            estorno.setDhUltimaAlteracao(new Date());
        } else {
            estorno = new EstornoFichaDestaque();
            estorno.setFichaDestaquePreenchida(ficha);
            estorno.setDsUsuarioSolicitante(usuario.getLogin());
            estorno.setDhSolicitacaoEstorno(new Date());
            estorno.setDsUsuarioSolicitante(usuario.getLogin());
            estorno.setDhUltimaAlteracao(new Date());
            estorno.setMotivoSolicitacao(motivoSolicitacao);
        }
        estorno.setSituacaoEstornoFicha(EstornoFichaDestaque.SOLICITADA);
        saveOrUpdate(estorno);
    }

    public void solicitarEstornos(
            List<FichaDestaquePreenchida> fichas,
            String justificativa,
            UsuarioSucupira usuario
    ) throws DAOException, NegocioException, SecurityException, IllegalStateException {
        for (FichaDestaquePreenchida ficha : fichas) {
            solicitarEstono(ficha, justificativa, usuario);
        }
    }

    public void aprovarEstornos(List<EstornoFichaDestaque> solicitacoes,
                                String justificativa,
                                UsuarioSucupira usuario) throws DAOException {
        for (EstornoFichaDestaque solicitacao : solicitacoes) {
            solicitacao.setJustificativaEstorno(justificativa);
            estornar(solicitacao, usuario);
        }
    }

    public void recusarEstornos(List<EstornoFichaDestaque> solicitacoes,
                                String justificativa,
                                UsuarioSucupira usuario) throws DAOException {
        for (EstornoFichaDestaque solicitacao : solicitacoes) {
            solicitacao.setJustificativaEstorno(justificativa);
            recusarEstorno(solicitacao, usuario);
        }
    }

    public boolean isFichaCompleta(FichaDestaquePreenchida ficha) {
        if (ValidatorUtil.isEmpty(ficha.getJustificativa())
                || ValidatorUtil.isEmpty(ficha.getParecer())) {
            return false;
        }
        return true;
    }
}
