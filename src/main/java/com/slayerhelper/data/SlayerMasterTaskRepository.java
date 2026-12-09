package com.slayerhelper.data;

import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.gameval.DBTableID;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
public class SlayerMasterTaskRepository {

	@Inject
	private Client client;

	@Getter
	private final Map<SlayerMaster, List<Integer>> masters = new HashMap<>();

	public void load() {
		masters.clear();

		List<Integer> masterRows = client.getDBTableRows(DBTableID.SlayerMasterTask.ID);
		Integer mortimerId = null;
		if (masterRows.contains(DBTableID.SlayerMasterTask.Row.MORTIMER_COCKATRICE)) {
			mortimerId = (Integer) client.getDBTableField(DBTableID.SlayerMasterTask.Row.MORTIMER_COCKATRICE,
				DBTableID.SlayerMasterTask.COL_MASTER_ID, 0)[0];
		}

		for (Integer dbTableRow : masterRows) {
			Integer masterId = (Integer) client.getDBTableField(dbTableRow, DBTableID.SlayerMasterTask.COL_MASTER_ID, 0)[0];
			Integer taskRow = (Integer) client.getDBTableField(dbTableRow, DBTableID.SlayerMasterTask.COL_TASK, 0)[0];
			List<SlayerMaster> matching = masterId.equals(mortimerId)
				? List.of(SlayerMaster.MORTIMER) : SlayerMaster.fromId(masterId);
			for (SlayerMaster master : matching) {
				masters.computeIfAbsent(master, k -> new ArrayList<>()).add(taskRow);
			}
		}
	}

	public void clear() {
		masters.clear();
	}

}
