import "./Yoni.css";

function Yoni() {
  return (
    <svg
      className="yoni-icon"
      viewBox="0 0 150 150"
      width="80"
      height="80"
      aria-hidden="true"
    >
      {/* Handle */}
      <rect
        x="60"
        y="21"
        width="30"
        height="26"
        rx="9"
        stroke="#426B64"
        strokeWidth="5"
        fill="none"
      />

      {/* Wheels */}
      <rect x="47" y="115" width="11" height="14" rx="5" fill="#426B64" />
      <rect x="92" y="115" width="11" height="14" rx="5" fill="#426B64" />

      {/* Suitcase body */}
      <rect x="36" y="37" width="78" height="85" rx="19" fill="#A5C8C0" />

      {/* Suitcase details */}
      <path
        d="M49 55 V105 M101 55 V105"
        stroke="#426B64"
        strokeWidth="2.5"
        strokeLinecap="round"
        opacity=".16"
      />

      {/* Eyes */}
      <g className="yoni-eyes">
        <ellipse cx="62" cy="77" rx="3.5" ry="5.5" fill="#426B64" />
        <ellipse cx="88" cy="77" rx="3.5" ry="5.5" fill="#426B64" />
      </g>

      {/* Smile */}
      <path
        d="M69 89 Q75 94 81 89"
        stroke="#426B64"
        strokeWidth="2.3"
        strokeLinecap="round"
        fill="none"
      />

      {/* Luggage tag */}
      <g transform="rotate(15 94 54)">
        <rect x="87" y="45" width="14" height="19" rx="4" fill="#FFF5E6" />
        <circle cx="94" cy="48" r="1.4" fill="#426B64" opacity=".5" />
        <text
          x="94"
          y="60"
          fontSize="11"
          fontWeight="bold"
          textAnchor="middle"
          fill="#426B64"
        >
          Y
        </text>
      </g>
    </svg>
  );
}

export default Yoni;
