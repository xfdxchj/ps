import com.shatteredpixel.shatteredpixeldungeon.levels.builders.PureLineBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class TestLine {

	static void run(int wanted) {
		ArrayList<Room> rooms = new ArrayList<>();
		EntranceRoom ent = new EntranceRoom();
		ent.setSizeCat();
		rooms.add(ent);
		for (int i = 0; i < wanted; i++) {
			EmptyRoom r = new EmptyRoom();
			r.setSizeCat();
			rooms.add(r);
		}
		ExitRoom ex = new ExitRoom();
		ex.setSizeCat();
		rooms.add(ex);

		PureLineBuilder b = new PureLineBuilder();
		ArrayList<Room> out = b.build(rooms);
		if (out == null) { System.out.println("wanted=" + wanted + ": NULL"); return; }

		int placed = 0;
		for (Room r : out) if (!(r instanceof ConnectionRoom) && r.width() > 0) placed++;

		Set<Room> seen = new HashSet<>();
		Deque<Room> q = new ArrayDeque<>();
		q.add(ent); seen.add(ent);
		while (!q.isEmpty()) {
			Room cur = q.poll();
			for (Room nb : cur.connected.keySet()) if (seen.add(nb)) q.add(nb);
		}
		int placedObjects = 0;
		for (Room r : out) if (r.width() > 0) placedObjects++;

		System.out.printf("wanted=%d -> placedRooms=%d/%d  connected=%d/%d  %s%n",
				wanted, placed, wanted + 2, seen.size(), placedObjects,
				(seen.size() == placedObjects ? "OK" : "BROKEN"));
	}

	public static void main(String[] args) {
		for (int w = 2; w <= 8; w++) run(w);
	}
}