package xyz.cliserkad.consortium;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

/**
 * Answers the end of turn prompt with queued actions, then with {@link EndTurnAction}. Declares bankruptcy when in debt, so
 * a case that leaves money below zero finishes instead of looping. Declines every other prompt.
 */
public class ScriptedClient implements GameClient {

	private final Queue<PlayerAction> actions;

	public ScriptedClient(final PlayerAction... actions) {
		this.actions = new ArrayDeque<>(List.of(actions));
	}

	@Override
	public PlayerAction poll(Player avatar, GameState gameState, Class<? extends PlayerAction> prompt) {
		if(prompt == EndTurnAction.class)
			return actions.isEmpty() ? new EndTurnAction() : actions.remove();
		else if(prompt == DeclareBankruptcyAction.class)
			return new DeclareBankruptcyAction();
		else
			return null;
	}

	@Override
	public void sendMessage(String message) {
		// scripted clients ignore messages
	}

	@Override
	public boolean update(GameState gameState) {
		return true;
	}

}
