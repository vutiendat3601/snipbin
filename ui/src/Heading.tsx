function Flight() {
  return (
    <svg
      className="flight"
      viewBox="0 0 340 124"
      aria-hidden="true"
      fill="none"
      stroke="currentColor"
      strokeWidth="2.5"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path
        d="M6 77C54 49 93 117 144 93C184 74 161 36 132 47C99 60 127 130 216 72"
        strokeWidth="2"
        strokeDasharray="6 7"
      />
      <g stroke="#211f2a" strokeWidth="3">
        <path d="m210 52 102-39-35 86-26-22-20 13 5-27Z" fill="#a695ff" />
        <path d="m236 63 76-50-102 39Z" fill="#dcd4ff" />
        <path d="m231 90 5-27 76-50-66 59Z" fill="#8066ef" />
        <path d="m231 90 15-18 5 5Z" fill="#211f2a" />
        <path d="m246 72 66-59-35 86Z" fill="#b6a6ff" />
        <path d="m273 86-14-12" stroke="#f7f4ff" />
      </g>
      <path d="m256 103-12 7m-6-11-17 8m-3-23-16 10" />
      <path
        d="M82 20q1 14 14 15-13 2-14 16-2-14-15-16 13-1 15-15Z"
        fill="#ffda67"
      />
      <path
        d="M316 74q1 10 11 12-10 2-11 12-2-10-12-12 10-2 12-12Z"
        fill="#ffda67"
      />
      <path d="M197 12v14m-7-7h14m-171 79v10m-5-5h10" />
    </svg>
  );
}

export function Heading({
  title,
  subtitle,
}: {
  title: string;
  subtitle: string;
}) {
  return (
    <div className="heading">
      <div>
        <h1>
          {title}
          <svg
            className="rays"
            width="36"
            height="36"
            viewBox="0 0 36 36"
            aria-hidden="true"
          >
            <path
              d="M5 16 9 4m6 17L27 9m-7 21 12-3"
              stroke="currentColor"
              strokeWidth="4.5"
              strokeLinecap="round"
            />
          </svg>
        </h1>
        <p>{subtitle}</p>
      </div>
      <Flight />
    </div>
  );
}
