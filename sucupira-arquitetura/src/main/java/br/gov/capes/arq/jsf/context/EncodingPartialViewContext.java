package br.gov.capes.arq.jsf.context;

import javax.faces.application.ViewExpiredException;
import javax.faces.context.ExternalContext;
import javax.faces.context.PartialResponseWriter;
import javax.faces.context.PartialViewContext;
import javax.faces.context.PartialViewContextWrapper;
import javax.faces.context.ResponseWriter;

import org.omnifaces.util.Ajax;


/**
 * This OmniFaces partial view context extends and improves the standard partial view context as follows:
 * <ul>
 * <li>Support for executing callback scripts by {@link PartialResponseWriter#startEval()}.</li>
 * <li>Support for adding arguments to ajax response.</li>
 * <li>Buffers the response until {@link ExternalContext#getResponseBufferSize()} regardless of
 * {@link ResponseWriter#flush()} calls (which defaults to <code>javax.faces.FACELETS_BUFFER_SIZE</code>).</li>
 * <li>Resettable buffer so that exceptions during ajax rendering can be properly handled.</li>
 * <li>Fixes the no-feedback problem when {@link ViewExpiredException} occurs during an ajax request on a restricted
 * page. The enduser will now properly be redirected to the login page.</li>
 * </ul>
 * You can use the {@link Ajax} utility class to easily add callback scripts and arguments.
 * <p>
 * This partial view context is already registered by OmniFaces' own <tt>faces-config.xml</tt> and thus gets
 * auto-initialized when the OmniFaces JAR is bundled in a webapp, so end-users do not need to register this partial
 * view context explicitly themselves.
 *
 */
public class EncodingPartialViewContext extends PartialViewContextWrapper {


	// Variables ------------------------------------------------------------------------------------------------------

	private PartialViewContext wrapped;
	private EncodingPartialResponseWriter writer;

	// Constructors ---------------------------------------------------------------------------------------------------

	/**
	 * Construct a new OmniFaces partial view context around the given wrapped partial view context.
	 * @param wrapped The wrapped partial view context.
	 */
	public EncodingPartialViewContext(PartialViewContext wrapped) {
		this.wrapped = wrapped;
	}

	// Actions --------------------------------------------------------------------------------------------------------

	@Override
	public PartialResponseWriter getPartialResponseWriter() {
		if (writer == null) {
			writer = new EncodingPartialResponseWriter(wrapped.getPartialResponseWriter());
		}

		return writer;
	}

	@Override
	public PartialViewContext getWrapped() {
		return wrapped;
	}

	@Override
	public void setPartialRequest(boolean isPartialRequest) {
		wrapped.setPartialRequest(isPartialRequest);
	}
}

