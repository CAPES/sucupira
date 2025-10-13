package br.gov.capes.arq.jsf.context;

import javax.faces.context.FacesContext;
import javax.faces.context.PartialViewContext;
import javax.faces.context.PartialViewContextFactory;

import org.omnifaces.context.OmniPartialViewContext;

/**
 * 
 * This partial view context factory takes care that the {@link OmniPartialViewContext} is properly initialized
 * 
 * @author Mário Melo
 * 
 */
public class EncodingPartialViewContextFactory extends PartialViewContextFactory {

	// Variables ------------------------------------------------------------------------------------------------------

	private PartialViewContextFactory wrapped;

	// Constructors ---------------------------------------------------------------------------------------------------

	/**
	 * Construct a new OmniFaces partial view context factory around the given wrapped factory.
	 * @param wrapped The wrapped factory.
	 */
	public EncodingPartialViewContextFactory(PartialViewContextFactory wrapped) {
		this.wrapped = wrapped;
	}

	// Actions --------------------------------------------------------------------------------------------------------

	/**
	 * Returns a new instance of {@link OmniPartialViewContext} which wraps the original partial view context.
	 */
	@Override
	public PartialViewContext getPartialViewContext(FacesContext context) {
		return new EncodingPartialViewContext(wrapped.getPartialViewContext(context));
	}

	/**
	 * Returns the wrapped factory.
	 */
	@Override
	public PartialViewContextFactory getWrapped() {
		return wrapped;
	}

}
