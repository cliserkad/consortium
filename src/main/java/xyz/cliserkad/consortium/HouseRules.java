package xyz.cliserkad.consortium;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

/**
 * Optional variations on the standard rules, read from the houseRules object of game-config.json. Every field defaults
 * to the official rule.
 */
public class HouseRules {

	/**
	 * Allows mortgaging a street while another street in its colour group holds houses; the official rules require
	 * selling every house in the group first
	 */
	public boolean mortgageWithHousesInGroup = false;
	/**
	 * Money each player starts with; the official rules give $1,500
	 */
	public int initialMoney = 1500;

	/**
	 * Reads a JSON null as the official rules, so "houseRules": null cannot leave {@link GameConfig#houseRules} null.
	 * Every other value goes to Gson's own reader and writer.
	 */
	public static class OfficialWhenNull implements TypeAdapterFactory {

		@Override
		@SuppressWarnings(
			"unchecked"
		)
		public <T> TypeAdapter<T> create(final Gson gson, final TypeToken<T> type) {
			final TypeAdapter<T> delegate = gson.getDelegateAdapter(this, type);
			return new TypeAdapter<>() {

				@Override
				public void write(final JsonWriter out, final T value) throws IOException {
					delegate.write(out, value);
				}

				@Override
				public T read(final JsonReader in) throws IOException {
					if(in.peek() == JsonToken.NULL) {
						in.nextNull();
						return (T) new HouseRules();
					}
					return delegate.read(in);
				}

			};
		}

	}

}
