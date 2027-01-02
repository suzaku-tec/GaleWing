import GaleWingApi from "../../api/galeWingApi";
import GaleWingGrid from "../feed/galeWingGrid";
import { dom, library } from '@fortawesome/fontawesome-svg-core';
import {
  faAnglesRight,
  faChevronRight,
  faAnglesLeft,
  faChevronLeft,
} from '@fortawesome/free-solid-svg-icons';

library.add(
  faAnglesRight,
  faChevronRight,
  faAnglesLeft,
  faChevronLeft,
);
dom.watch();

window.addEventListener('load', () => {
  document.getElementById('agentList').addEventListener('change', e => {
    const target = e.target as HTMLSelectElement | null;
    if (!target || target.value === "") {
      return;
    }

    const agentId = target.value;
    GaleWingApi.getInstance().agentRecommendFeed(agentId).then(response => {
      // Handle the response
      const recommendedFeeds = response.data; // Assuming the API returns an array of recommended feeds
      const grid = GaleWingGrid.getInstance();
      grid.setupGrid(recommendedFeeds);
    });

  });

  const agentList = <HTMLSelectElement>document.getElementById('agentList');
  const agentId = agentList.value;
  if (agentId !== "") {
    GaleWingApi.getInstance().agentRecommendFeed(agentId).then(response => {
      // Handle the response
      const recommendedFeeds = response.data; // Assuming the API returns an array of recommended feeds
      GaleWingGrid.getInstance().setupGrid(recommendedFeeds);
    });
  }
});
