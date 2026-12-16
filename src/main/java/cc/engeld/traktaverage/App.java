package cc.engeld.traktaverage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

import com.uwetrottmann.trakt5.TraktV2;
import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.UserSlug;
import com.uwetrottmann.trakt5.enums.Extended;
import com.uwetrottmann.trakt5.enums.RatingsFilter;
import com.uwetrottmann.trakt5.services.Users;

import retrofit2.Response;

public class App {
	private static final Logger LOG = LogManager.getLogger();

	private static TraktV2 trakt = null;

	public static void setTrakt(TraktV2 trakt) {
		App.trakt = trakt;
	}

	protected static TraktV2 getTrakt() {
		return trakt;
	}

	private static HashMap<String, HashMap<Integer, List<RatedEpisode>>> getAllRatedEpisodesGroupedByShows(Users users) {
		LOG.trace("getAllRatedEpisodesByShows(): enter");
		try {
			Response<List<RatedEpisode>> response = users.ratingsEpisodes(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute();

			if (response.isSuccessful()) {
				List<RatedEpisode> episodes = response.body();
				HashMap<String, HashMap<Integer, List<RatedEpisode>>> ratedEpisodesGrouped = new HashMap<String, HashMap<Integer, List<RatedEpisode>>>();

				for (RatedEpisode episode : episodes) {
					if (!ratedEpisodesGrouped.containsKey(episode.show.title)) { // show not yet existent
						HashMap<Integer, List<RatedEpisode>> tmpHashMap = new HashMap<Integer, List<RatedEpisode>>();

						List<RatedEpisode> list = new ArrayList<RatedEpisode>();
						list.add(episode);

						tmpHashMap.put(episode.episode.season, list);
						ratedEpisodesGrouped.put(episode.show.title, tmpHashMap);
					} else { // shows already in map
						HashMap<Integer, List<RatedEpisode>> tmpHashMap = ratedEpisodesGrouped.get(episode.show.title);

						if (!tmpHashMap.containsKey(episode.episode.season)) { // show exists, but season doesnt
							List<RatedEpisode> list = new ArrayList<RatedEpisode>();
							list.add(episode);
							tmpHashMap.put(episode.episode.season, list);
							ratedEpisodesGrouped.replace(episode.show.title, tmpHashMap);
						} else { // show exists, season exists
							List<RatedEpisode> list = (List<RatedEpisode>) tmpHashMap.get(episode.episode.season);
							list.add(episode);

							tmpHashMap.replace(episode.episode.season, list);
							ratedEpisodesGrouped.replace(episode.show.title, tmpHashMap);
						}

					}
				}
				System.out.println("Rated " + episodes.size() + " Episodes from " + ratedEpisodesGrouped.size() + " Shows so far!");
				LOG.trace("getAllRatedEpisodesByShows(): leave");
				return ratedEpisodesGrouped;

			} else {
				if (response.code() == 401) {
					LOG.error("authorization required, supply a valid OAuth access token");
					return null;
				} else {
					LOG.error("the request failed for some other reason with response-code" + response.code());
					return null;
				}
			}
		} catch (Exception e) {
			LOG.error("getAllRatedEpisodesByShows(): houston, we have an exception: " + e.getMessage());
			return null;
		}
	}

	private static void printRatings(HashMap<String, HashMap<Integer, List<RatedEpisode>>> groupedEpisodes) {
		for (Entry<String, HashMap<Integer, List<RatedEpisode>>> entry : groupedEpisodes.entrySet()) {
			System.out.println("===========================================================================");
			System.out.println("> Show: " + entry.getKey());
			System.out.println("---------------------------------------------------------------------------");

			int showAverageRating = 0;
			HashMap<Integer, List<RatedEpisode>> value = (HashMap<Integer, List<RatedEpisode>>) entry.getValue(); // map<season, ratedEpi>
			for (Entry<Integer, List<RatedEpisode>> entry2 : value.entrySet()) {
				Integer season = entry2.getKey();
				List<RatedEpisode> seasonEpisodes = entry2.getValue();
				System.out.println();
				System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
				System.out.println(">> Season " + season);
				System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");

				int seasonAverageRating = 0;
				for (RatedEpisode episode : seasonEpisodes) {
					seasonAverageRating += episode.rating.value;
					System.out.println("+ Episode '" + episode.episode.title + "' (" + Stats.episodeCode(episode.episode.season, episode.episode.number) + ") was rated " + episode.rating + "/10");
				}

				System.out.println("");
				int seasonAverage = (seasonAverageRating / (seasonEpisodes.size()));
				System.out.println(">> Average season rating is: " + seasonAverage);
				showAverageRating += seasonAverage;
			}
			System.out.println("");
			int showAverage = (showAverageRating / (value.size()));
			System.out.println("> Average show rating is: " + showAverage);
			System.out.println("");
		}
	}
	
	private static HashMap<String, RatedSeason> getAllRatedSeasonsByShows(Users users) {
		LOG.trace("getAllRatedSeasonsByShows(): enter");
		try {
			Response<List<RatedSeason>> response = users.ratingsSeasons(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute();

			if (response.isSuccessful()) {
				List<RatedSeason> seasons = response.body();
				HashMap<String, RatedSeason> ratedSeasonGrouped = new HashMap<String, RatedSeason>();
				
				for (RatedSeason ratedSeason : seasons) {
					ratedSeasonGrouped.put(ratedSeason.show.title, ratedSeason);
					System.out.println("Show " + ratedSeason.show.title + " - "+ ratedSeason.season.title + " was rated " + ratedSeason.rating + "/10");
				}
				

				LOG.trace("getAllRatedSeasonsByShows(): leave");
				return ratedSeasonGrouped;
			}
		} catch (Exception e) {
			LOG.error("getAllRatedSeasonsByShows(): houston, we have an exception: " + e.getMessage());
			return null;
		}
		return null;
	}
	
	private static HashMap<String, RatedShow> getAllRatedShows(Users users){
		LOG.trace("getAllRatedShows(): enter");

		try {
			Response<List<RatedShow>> response = users.ratingsShows(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute();

			if (response.isSuccessful()) {
				List<RatedShow> ratedShows = response.body();
				HashMap<String, RatedShow> tmpHashMap = new HashMap<String, RatedShow>();

				for (RatedShow ratedShow : ratedShows) {
					tmpHashMap.put(ratedShow.show.title, ratedShow);
					System.out.println("Show " + ratedShow.show.title + " was rated " + ratedShow.rating + "/10");
				}

				LOG.trace("getAllRatedShows(): leave");
				return tmpHashMap;
			}
		} catch (Exception e) {
			LOG.error("getAllRatedShows(): houston, we have an exception: " + e.getMessage());
			return null;
		}
		return null;
	}
	
	private static void compareRatings(HashMap<String, HashMap<Integer, List<RatedEpisode>>> ratedEpisodesGrouped, 
															 	 HashMap<String, RatedSeason> ratedSeasonsGrouped, 
															 			    HashMap<String, RatedShow> ratedShows ) {
		
		for (Entry<String, HashMap<Integer, List<RatedEpisode>>> entry : ratedEpisodesGrouped.entrySet()) {
			System.out.println("===========================================================================");
			System.out.println("> Show: " + entry.getKey());
			System.out.println("---------------------------------------------------------------------------");

			float showAverageRating = 0;
			RatedShow tmpShow = ratedShows == null ? null : ratedShows.get(entry.getKey());
			
			HashMap<Integer, List<RatedEpisode>> value = (HashMap<Integer, List<RatedEpisode>>) entry.getValue(); // map<season, ratedEpi>
			for (Entry<Integer, List<RatedEpisode>> entry2 : value.entrySet()) {
				Integer season = entry2.getKey();
				List<RatedEpisode> seasonEpisodes = entry2.getValue();
				System.out.println();
				System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
				System.out.println(">> Season " + season);
				System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");

				float seasonAverageRating = 0;
				RatedSeason tmpSeason = ratedSeasonsGrouped == null ? null : ratedSeasonsGrouped.get(entry.getKey());
				for (RatedEpisode episode : seasonEpisodes) {
					seasonAverageRating += episode.rating.value;
					System.out.println("+ Episode '" + episode.episode.title + "' (" + Stats.episodeCode(episode.episode.season, episode.episode.number) + ") was rated " + episode.rating + "/10");
				}

				System.out.println("");
				float seasonAverage = (seasonAverageRating / (float)(seasonEpisodes.size()));
				System.out.println(">> Average season rating is: " + seasonAverage);
				if(tmpSeason != null && tmpSeason.season.number.equals(season)) {
					System.out.println("$$ trakt season rating is: " + tmpSeason.rating );
					
				}
				showAverageRating += seasonAverage;
			}
			System.out.println("");
			float showAverage = (showAverageRating / (float)(value.size()));
			
			System.out.println("> Average show rating is: " + showAverage);
			if(tmpShow != null) {
				System.out.println("$ trakt show rating is: " + tmpShow.rating );
			}
			
			System.out.println("");
		}
	}

	public static void main(String[] args) {
		Configurator.setRootLevel(Level.WARN);
		LOG.trace("main(): enter");

		try {
			Config config = Config.load(Config.defaultPath());
			String clientId = config.require(Config.CLIENT_ID);
			// the secret is optional: new Trakt apps don't have one
			TraktOAuth oauth = new TraktOAuth(TraktOAuth.DEFAULT_BASE_URL, clientId, config.get(Config.CLIENT_SECRET));

			if (!Auth.authenticate(oauth, config)) {
				System.exit(1);
			}
			trakt = new TraktV2(clientId);
			trakt.accessToken(config.require(Config.ACCESS_TOKEN));
		} catch (IllegalStateException | IOException e) {
			System.err.println(e.getMessage());
			System.exit(1);
		}

		// map<Show, map<Season, ratedEpi>>
		HashMap<String, HashMap<Integer, List<RatedEpisode>>> ratedEpisodesGrouped = getAllRatedEpisodesGroupedByShows(trakt.users());
		HashMap<String, RatedSeason> ratedSeasonGrouped = getAllRatedSeasonsByShows(trakt.users());
		HashMap<String, RatedShow> ratedShow = getAllRatedShows(trakt.users());

		if (ratedEpisodesGrouped == null) {
			System.exit(1);
		}
		if (ratedSeasonGrouped == null || ratedShow == null) {
			System.err.println("Warning: could not load existing season/show ratings, comparison will be incomplete.");
		}

		compareRatings(ratedEpisodesGrouped, ratedSeasonGrouped, ratedShow);
		LOG.trace("main(): leave");
	}

}
